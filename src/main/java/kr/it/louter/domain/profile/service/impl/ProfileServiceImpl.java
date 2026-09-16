package kr.it.louter.domain.profile.service.impl;

import jakarta.mail.internet.MimeMessage;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.MailSendException;
import kr.it.louter.domain.auth.exception.ValidationException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.RedisService;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.post.repository.PostFileRepository;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.domain.profile.service.ProfileService;
import kr.it.louter.domain.profile.exception.ProfileUserEquippedNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;
    private final HeartService heartService;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final RedisService redisService;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final FileService fileService;
    private final PostFileRepository postFileRepository;
    private final MentoringFileRepository mentoringFileRepository;
    private final PointService pointService;

    private static final String FROM_EMAIL = "teamlouter@gmail.com";
    private static final long EMAIL_CODE_TTL = 5 * 60 * 1000L;
    private static final String WITHDRAWAL_CODE_PREFIX = "email:withdrawal:";

    protected String generateCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    // 프로필 조회
    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile() {
        User currentUser = authService.getCurrentUser();
        Long userId = currentUser.getUserId();
        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileUserEquippedNotFoundException("장착 정보를 찾을 수 없습니다"));

        return ProfileResponse.from(
                currentUser,
                postService.countMyPosts(userId),
                commentService.countMyComments(userId),
                heartService.countMyHearts(userId),
                heartService.getMyReceivedLikeCount(),
                equipped,
                fileService::resolveFileUrl
        );
    }

    // 프로필 수정
    @Override
    @Transactional
    public ProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User currentUser = authService.getCurrentUser();
        boolean githubRegistered = !StringUtils.hasText(currentUser.getGithubUrl())
                && StringUtils.hasText(request.getGithubId());
        boolean linkedinRegistered = !StringUtils.hasText(currentUser.getLinkedinUrl())
                && StringUtils.hasText(request.getLinkedinId());

        if (request.getUserName() != null) {
            currentUser.setUserName(request.getUserName());
        }
        if (request.getProfileImageUrl() != null) {
            String oldProfileImage = currentUser.getProfileImageUrl();

            String newProfileImage = fileService.normalizeStorageValue(
                    request.getProfileImageUrl(),
                    "profiles"
            );

            currentUser.setProfileImageUrl(newProfileImage);

            if (!Objects.equals(oldProfileImage, newProfileImage)) {
                fileService.deleteAfterCommit(oldProfileImage);
            }
        }
        if (request.getStudentId() != null) {
            currentUser.setStudentId(request.getStudentId());
            currentUser.setGeneration(determineGenerationByStudentId(request.getStudentId()));
        }
        if (request.getMajors() != null) {
            currentUser.getMajors().clear();
            currentUser.getMajors().addAll(request.getMajors());
        }
        if (request.getGithubId() != null) {
            currentUser.setGithubUrl(request.getGithubId());
        }
        if (request.getLinkedinId() != null) {
            currentUser.setLinkedinUrl(request.getLinkedinId());
        }

        Long userId = currentUser.getUserId();
        if (githubRegistered) {
            pointService.grantPoint(userId, PointType.GITHUB_REGISTERED, userId);
        }
        if (linkedinRegistered) {
            pointService.grantPoint(userId, PointType.LINKEDIN_REGISTERED, userId);
        }

        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ProfileUserEquippedNotFoundException("장착 정보를 찾을 수 없습니다"));

        return ProfileResponse.from(
                currentUser,
                postService.countMyPosts(userId),
                commentService.countMyComments(userId),
                heartService.countMyHearts(userId),
                heartService.getMyReceivedLikeCount(),
                equipped,
                fileService::resolveFileUrl
        );
    }

    // 회원 탈퇴 이메일 인증
    @Override
    @Transactional
    public String sendWithdrawalEmail() {
        User currentUser = authService.getCurrentUser();
        String code = generateCode();
        redisService.setRefreshToken(WITHDRAWAL_CODE_PREFIX + currentUser.getUserEmail(), code, EMAIL_CODE_TTL);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(currentUser.getUserEmail());
            helper.setSubject("Louter 이메일 인증코드 : " + code);

            Context context = new Context();
            context.setVariable("code", code);

            String html = templateEngine.process("withdrawal", context);
            helper.setText(html, true);

            helper.addInline(
                    "image",
                    new ClassPathResource("static/Louter.png")
            );
            mailSender.send(message);
            return code;
        } catch (Exception e) {
            e.printStackTrace();
            throw new MailSendException("전송 중 오류: " + e.getMessage());
        }
    }

    // 이메일 인증 및 삭제
    @Transactional
    @Override
    public boolean verifyAndDelete(String inputCode) {
        User currentUser = authService.getCurrentUser();
        String savedCode = redisService.getRefreshToken(
                WITHDRAWAL_CODE_PREFIX + currentUser.getUserEmail()
        );

        if (savedCode == null || !savedCode.equals(inputCode)) {
            return false;
        }
        Long userId = currentUser.getUserId();
        List<Long> userIds = List.of(userId);
        List<String> fileKeys = new ArrayList<>();
        fileKeys.add(currentUser.getProfileImageUrl());
        fileKeys.addAll(postFileRepository.findFileUrlsByUserIds(userIds));
        fileKeys.addAll(mentoringFileRepository.findFileUrlsByUserIds(userIds));

        redisService.deleteRefreshToken(WITHDRAWAL_CODE_PREFIX + currentUser.getUserEmail());
        redisService.deleteRefreshToken(currentUser.getUserEmail());
        userRepository.deleteById(userId);
        fileService.deleteAfterCommit(fileKeys);
        return true;
    }

    @Override
    public int determineGenerationByStudentId(Integer studentId) {
        int grade = studentId / 1000;

        return switch (grade) {
            case 3 -> 1;
            case 2 -> 2;
            case 1 -> 3;
            default -> throw new ValidationException("잘못된 학번입니다.");
        };
    }

    @Override
    public int getUserPoint() {
        User currentUser = authService.getCurrentUser();
        return currentUser.getUserPoint();
    }
}
