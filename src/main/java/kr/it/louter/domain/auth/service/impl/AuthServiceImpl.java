package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.dto.request.GoogleExtraRequest;
import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.ResetPasswordRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.entity.Nickname;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.*;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.jwt.JwtUtil;
import kr.it.louter.domain.auth.repository.NicknameRepository;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.auth.service.RedisService;
import kr.it.louter.domain.auth.service.ValidationService;
import kr.it.louter.global.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    @Value("${club.signup-code}")
    private String clubCode;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ValidationService validationService;
    private final JwtUtil jwtUtil;
    private final RedisService redisService;
    private final NicknameRepository nicknameRepository;
    private final EmailService emailService;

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
        String defaultProfileImg = "https://api.louter.site/files/download/f5ccfd3e-12fb-4e53-9aa2-bb5020936d88.png";
        List<String> nicknames = assignNicknames();

        validationService.checkNull(signupRequest);
        validationService.checkPassword(userPassword, confirmPassword);
        validationService.checkEmail(userEmail);
        validationService.checkExistAccount(userEmail, provider);

        User user = User.builder()
                .studentId(studentId)
                .role(role)
                .nickname1(nicknames.get(0))
                .nickname2(nicknames.get(1))
                .nickname3(nicknames.get(2))
                .generation(determineGenerationByStudentId(studentId))
                .userName(userName)
                .userPassword(passwordEncoder.encode(userPassword))
                .userEmail(userEmail)
                .userProvider(provider)
                .profileImageUrl(defaultProfileImg)
                .build();

        userRepository.save(user);
    }

    @Override
    @Transactional
    public Map<String, String> login(LoginRequest loginRequest) {
        validationService.checkNull(loginRequest);

        String userEmail = loginRequest.getUserEmail();
        String userPassword = loginRequest.getUserPassword();

        Optional<User> tempUser = userRepository.findByUserEmail(userEmail);
        if (tempUser.isEmpty()) {
            throw new UserNotFoundException("유저 조회 실패");
        }

        User user = tempUser.get();
        if (user.getUserProvider() != Provider.SELF) {
            throw new SocialAccountLoginException("소셜 로그인 사용자입니다. Google 로그인을 이용해주세요.");
        }

        if (!passwordEncoder.matches(userPassword, user.getUserPassword())) {
            throw new UserNotFoundException("유저 조회 실패");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId(), user.getRole().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        String rtKey = "RefreshToken:" + user.getUserId();
        redisService.setRefreshToken(rtKey, refreshToken, jwtTokenProvider.getRefreshTokenExpiration());
        Map<String, String> tokens = new HashMap<>();
        tokens.put("access_token", accessToken);
        tokens.put("refresh_token", refreshToken);

        return tokens;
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
    public User getUser(String userEmail) {
        return userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("유저 조회 실패"));
    }

    @Transactional
    @Override
    public void extraSignup(Long userId, GoogleExtraRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));

        if (!clubCode.equals(request.getClubCode())) {
            throw new InvalidClubCodeException("동아리 코드가 일치하지 않습니다.");
        }

        if (user.getNickname1() == null) {
            List<String> nicknames = assignNicknames();
            user.setNickname1(nicknames.get(0));
            user.setNickname2(nicknames.get(1));
            user.setNickname3(nicknames.get(2));
        }

        int grade = request.getStudentId() / 1000;
        Role role = (grade == 1) ? Role.MENTEE : Role.MENTOR;
        List<String> nicknames = assignNicknames();
        user.setUserName(request.getUserName());
        user.setGeneration(determineGenerationByStudentId(request.getStudentId()));
        user.setStudentId(request.getStudentId());
        user.setRole(role);
        user.setNickname1(nicknames.get(0));
        user.setNickname2(nicknames.get(1));
        user.setNickname3(nicknames.get(2));
        user.setRegistered(true);
        userRepository.save(user);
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
    @Transactional
    public void findPassword(String userEmail) {
        User user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("해당 정보를 가진 사용자가 없습니다."));
        if (user.getUserProvider() != Provider.SELF) {
            throw new SocialAccountLoginException("소셜 로그인 사용자입니다.");
        }
        String token = UUID.randomUUID().toString();
        log.info("Reset Token: {}", token);
        String key = "PasswordReset:" + token;
        redisService.setRefreshToken(key, userEmail, 30 * 60 * 1000L);

        emailService.sendPasswordResetEmail(userEmail, token);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String key = "PasswordReset:" + request.getToken();
        String userEmail = redisService.getRefreshToken(key);

        if (userEmail == null) {
            throw new InvalidTokenException("링크가 만료되었거나 유효하지 않습니다.");
        }

        validationService.checkPassword(request.getNewPassword(), request.getConfirmPassword());
        User user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));

        user.setUserPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        redisService.deleteRefreshToken(key);
    }

    @Transactional
    protected List<String> assignNicknames() {
        List<Nickname> selected = nicknameRepository
                .findAvailableRandomNicknames(PageRequest.of(0, 3));

        if (selected.size() < 3) {
            throw new RuntimeException("사용 가능한 닉네임이 부족합니다.");
        }

        try {
            nicknameRepository.deleteAll(selected);
        } catch (ObjectOptimisticLockingFailureException e) {
            return assignNicknames(); // 충돌 시 재시도
        }

        return selected.stream()
                .map(Nickname::getNickname)
                .toList();
    }
}
