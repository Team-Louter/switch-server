package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.dto.request.GoogleExtraRequest;
import kr.it.louter.domain.auth.dto.OAuthLoginResult;
import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.ResetPasswordRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.*;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.jwt.JwtUtil;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.auth.service.OAuthCodeService;
import kr.it.louter.domain.auth.service.RedisService;
import kr.it.louter.domain.auth.service.ValidationService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.global.exception.AuthenticationException;
import kr.it.louter.global.properties.AwsS3Properties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private static final String PASSWORD_RESET_KEY_PREFIX = "PasswordReset:v2:";

    @Value("${club.signup-code}")
    private String clubCode;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ValidationService validationService;
    private final JwtUtil jwtUtil;
    private final RedisService redisService;
    private final OAuthCodeService oauthCodeService;
    private final EmailService emailService;
    private final AwsS3Properties awsS3Properties;
    private final ProfileUserEquippedRepository profileUserEquippedRepository; // 유저 생성시 ProfileUserEquipped 에 row를 추가하기 위한 의존성 주입
    private final PointService pointService;

    @Override
    @Transactional
    public void signup(SignupRequest signupRequest) {
        validationService.checkNull(signupRequest);

        if (!clubCode.equals(signupRequest.getClubCode())) {
            throw new InvalidClubCodeException("동아리 코드가 일치하지 않습니다.");
        }

        Integer studentId = signupRequest.getStudentId();
        int grade = studentId / 1000;
        Role role = (grade == 1) ? Role.MENTEE : Role.MENTOR;
        String userName = signupRequest.getUserName();
        String userPassword = signupRequest.getUserPassword();
        String confirmPassword = signupRequest.getConfirmPassword();
        String userEmail = signupRequest.getUserEmail();
        Provider provider = Provider.SELF;
        String defaultProfileKey = awsS3Properties.getS3().getDefaultProfileKey();

        validationService.checkNull(signupRequest);
        validationService.checkPassword(userPassword, confirmPassword);
        validationService.checkEmail(userEmail);
        validationService.checkExistAccount(userEmail, provider);

        User user = User.builder()
                .studentId(studentId)
                .role(role)
                .generation(determineGenerationByStudentId(studentId))
                .userName(userName)
                .userPassword(passwordEncoder.encode(userPassword))
                .userEmail(userEmail)
                .userProvider(provider)
                .profileImageUrl(defaultProfileKey)
                .userPoint(0)
                .build();

        userRepository.save(user);

        ProfileUserEquipped equipped = ProfileUserEquipped.builder()
                .user(user)
                .build();
        profileUserEquippedRepository.save(equipped);

        pointService.grantPoint(user.getUserId(), PointType.SIGN_UP, user.getUserId());
    }

    @Override
    @Transactional
    public Map<String, String> login(LoginRequest loginRequest) {
        validationService.checkNull(loginRequest);

        String loginEmail = normalizeLoginEmail(loginRequest.getUserEmail());

        User user = findUserByLoginEmail(loginEmail);

        if (user.getUserProvider() == Provider.GOOGLE && !matchesRecoveryEmail(user, loginEmail)) {
            throw new SocialAccountLoginException("Google 가입 사용자는 복구 이메일로 로그인해주세요.");
        }

        if (user.getUserPassword() == null
                || !passwordEncoder.matches(loginRequest.getUserPassword(), user.getUserPassword()
        )) {
            throw new UserNotFoundException("유저 조회 실패");
        }

        userRepository.updateLastLoginAt(user.getUserId(), LocalDateTime.now());

        return issueTokens(user);
    }

    @Override
    @Transactional
    public OAuthLoginResult exchangeGoogleOAuthCode(String code) {
        Long userId = oauthCodeService.consume(code);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new OAuthFlowException(
                        "OAUTH_USER_NOT_FOUND",
                        "OAuth 사용자 정보를 찾을 수 없습니다."
                ));

        userRepository.updateLastLoginAt(user.getUserId(), LocalDateTime.now());
        Map<String, String> tokens = issueTokens(user);

        return new OAuthLoginResult(
                user,
                tokens.get("access_token"),
                tokens.get("refresh_token")
        );
    }

    @Override
    @Transactional
    public void logout(String accessToken) {
        Long userId = jwtTokenProvider.getUserIdFromToken(accessToken);
        String rtKey = "RefreshToken:" + userId;
        long remainingTime = jwtTokenProvider.getExpiration(accessToken);
        if (remainingTime > 0) {
            redisService.addToBlacklist(accessToken, remainingTime);
        }
    }

    @Override
    public String refreshAccessToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new InvalidTokenException("유효하지 않은 Refresh Token입니다.");
        }
        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        String rtKey = "RefreshToken:" + userId;
        String storedToken = redisService.getRefreshToken(rtKey);
        if (storedToken == null || !storedToken.equals(refreshToken)) {
            throw new InvalidTokenException("RefreshToken이 일치하지 않습니다.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));
        return jwtTokenProvider.generateAccessToken(user.getUserId(), user.getRole().name());
    }

    @Override
    public User getUser(String loginEmail) {
        return findUserByLoginEmail(normalizeLoginEmail(loginEmail));
    }

    @Transactional
    @Override
    public void extraSignup(Long userId, GoogleExtraRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));

        if (!clubCode.equals(request.getClubCode())) {
            throw new InvalidClubCodeException("동아리 코드가 일치하지 않습니다.");
        }

        int grade = request.getStudentId() / 1000;
        Role role = (grade == 1) ? Role.MENTEE : Role.MENTOR;
        user.setUserName(request.getUserName());
        user.setGeneration(determineGenerationByStudentId(request.getStudentId()));
        user.setStudentId(request.getStudentId());
        user.setRole(role);
        if (user.getUserPoint() == null) {
            user.setUserPoint(0);
        }
        user.setRegistered(true);
        userRepository.save(user);

        pointService.grantPoint(user.getUserId(), PointType.SIGN_UP, user.getUserId());
    }

    @Override
    public User getCurrentUser(){
        Long userId = jwtUtil.getCurrentUserId();

        if (userId == null) {
            throw new AuthenticationException("로그인이 필요합니다.");
        }
        return userRepository.findByIdWithMajors(userId)
                .orElseThrow(() -> new AuthenticationException("유효하지 않은 인증 정보입니다."));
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
    public String findEmail(String userName, Integer studentId) {
        User user = userRepository.findByUserNameAndStudentId(userName, studentId)
                .orElseThrow(() -> new UserNotFoundException("해당 정보를 가진 사용자가 없습니다."));
      
        if (user.getUserProvider() != Provider.SELF) {
            throw new SocialAccountLoginException("소셜 로그인 사용자입니다.");
        }
        return user.getUserEmail();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        String normalizedEmail = normalizeLoginEmail(email);

        return userRepository
                .existsByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(normalizedEmail, normalizedEmail);
    }

    @Override
    @Transactional
    public void findPassword(String email) {
        String loginEmail = normalizeLoginEmail(email);
        User user = findUserByLoginEmail(loginEmail);

        if (user.getUserProvider() == Provider.GOOGLE && !matchesRecoveryEmail(user, loginEmail)) {
            throw new SocialAccountLoginException("Google 가입 사용자는 복구 이메일을 사용해주세요.");
        }

        String token = UUID.randomUUID().toString();
        String key = PASSWORD_RESET_KEY_PREFIX + token;
        String resetTarget = user.getUserId() + ":" + loginEmail;

        redisService.setRefreshToken(key, resetTarget, 30 * 60 * 1000L);
        emailService.sendPasswordResetEmail(loginEmail, token);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String key = PASSWORD_RESET_KEY_PREFIX + request.getToken();
        String resetTarget = redisService.getRefreshToken(key);

        if (resetTarget == null) {
            throw new InvalidTokenException("링크가 만료되었거나 유효하지 않습니다.");
        }

        String[] targetParts = resetTarget.split(":", 2);
        if (targetParts.length != 2 || targetParts[1].isBlank()) {
            throw new InvalidTokenException("링크가 만료되었거나 유효하지 않습니다.");
        }

        Long userId;
        try {
            userId = Long.parseLong(targetParts[0]);
        } catch (NumberFormatException exception) {
            throw new InvalidTokenException("링크가 만료되었거나 유효하지 않습니다.");
        }

        validationService.checkPassword(request.getNewPassword(), request.getConfirmPassword());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidTokenException("링크가 만료되었거나 유효하지 않습니다."));

        String loginEmail = targetParts[1];
        boolean emailStillLinked = matchesRecoveryEmail(user, loginEmail)
                || (user.getUserProvider() == Provider.SELF
                && user.getUserEmail().equalsIgnoreCase(loginEmail));

        if (!emailStillLinked) {
            throw new InvalidTokenException("이메일 정보가 변경되었습니다. 재설정 링크를 다시 요청해주세요.");
        }

        user.setUserPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
        redisService.deleteRefreshToken(key);
    }

    private Map<String, String> issueTokens(User user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId(), user.getRole().name());

        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        String refreshTokenKey = "RefreshToken:" + user.getUserId();

        redisService.setRefreshToken(refreshTokenKey, refreshToken, jwtTokenProvider.getRefreshTokenExpiration());

        Map<String, String> tokens = new HashMap<>();
        tokens.put("access_token", accessToken);
        tokens.put("refresh_token", refreshToken);

        return tokens;
    }

    private User findUserByLoginEmail(String loginEmail) {
        List<User> users = userRepository
                        .findAllByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(loginEmail, loginEmail);

        if (users.size() != 1) {
            throw new UserNotFoundException("유저 조회 실패");
        }

        return users.getFirst();
    }

    private boolean matchesRecoveryEmail(User user, String loginEmail) {
        return user.getRecoveryEmail() != null && user.getRecoveryEmail().equalsIgnoreCase(loginEmail);
    }

    private String normalizeLoginEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
