package kr.it.louter.domain.profile.service.impl;

import jakarta.mail.internet.MimeMessage;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.MailSendException;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.RedisService;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;
import kr.it.louter.domain.profile.service.ProfileService;
import kr.it.louter.global.constant.SocialUrlConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;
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

        return ProfileResponse.builder()
                .userId(userId)
                .userName(currentUser.getUserName())
                .userEmail(currentUser.getUserEmail())
                .grade(currentUser.getGrade())
                .classRoom(currentUser.getClassRoom())
                .number(currentUser.getNumber())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .majors(currentUser.getMajors())
                .githubUrl(currentUser.getGithubUrl())
                .linkedinUrl(currentUser.getLinkedinUrl())
                .role(currentUser.getRole())
                .postCount(postService.countMyPosts(userId))
                .commentCount(commentService.countMyComments(userId))
                .likedPostCount(heartService.countMyHearts(userId))
                .receivedLikeCount(heartService.getMyReceivedLikeCount())
                .build();
    }

    // 프로필 수정
    @Override
    @Transactional
    public ProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User currentUser = authService.getCurrentUser();
        if (request.getUserName() != null) {
            currentUser.setUserName(request.getUserName());
        }
        if (request.getProfileImageUrl() != null) {
            currentUser.setProfileImageUrl(request.getProfileImageUrl());
        }
        if (request.getHakbun() != null) {
            currentUser.setHakbun(request.getHakbun());
        }
        if (request.getMajors() != null) {
            currentUser.getMajors().clear();
            currentUser.getMajors().addAll(request.getMajors());
        }
        if (request.getGithubId() != null) {
            if (request.getGithubId().isBlank()) {
                currentUser.setGithubUrl(null);
            } else {
                currentUser.setGithubUrl(
                        SocialUrlConstants.GITHUB + request.getGithubId().trim()
                );
            }
        }
        if (request.getLinkedinId() != null) {
            if (request.getLinkedinId().isBlank()) {
                currentUser.setLinkedinUrl(null);
            } else {
                currentUser.setLinkedinUrl(
                        SocialUrlConstants.LINKEDIN + request.getLinkedinId().trim()
                );
            }
        }

        return ProfileResponse.from(currentUser,
                postService.countMyPosts(currentUser.getUserId()),
                commentService.countMyComments(currentUser.getUserId()),
                heartService.countMyHearts(currentUser.getUserId()),
                heartService.getMyReceivedLikeCount());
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

    // 이메일 인증
    @Override
    public Boolean verifyEmail(String inputCode) {
        User currentUser = authService.getCurrentUser();
        String savedCode = redisService.getRefreshToken(WITHDRAWAL_CODE_PREFIX + currentUser.getUserEmail());
        if (savedCode == null) {
            return false;
        }
        boolean isMatch = savedCode.equals(inputCode);
        if (isMatch) {
            redisService.deleteRefreshToken(WITHDRAWAL_CODE_PREFIX + currentUser.getUserEmail());
        }
        return isMatch;
    }

    // 유저 탈퇴
    @Override
    @Transactional
    public void deleteByEmail() {
        User currentUser = authService.getCurrentUser();
        User user = userRepository.findByUserEmail(currentUser.getUserEmail())
                .orElseThrow(() -> new UserNotFoundException("유저 없음"));
        userRepository.delete(user);
    }

}
