package kr.it.louter.domain.auth.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.dto.request.*;
import kr.it.louter.domain.auth.dto.response.LoginResponse;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.auth.service.TurnstileVerificationService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private static final String LOGIN_ACTION = "login";
    private static final String EMAIL_VERIFICATION_ACTION = "email_verification";

    private final AuthService authService;
    private final EmailService emailService;
    private final TurnstileVerificationService turnstileVerificationService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/signup")
    public ResponseEntity<Object> signup(@RequestBody @Valid SignupRequest signupRequest) {
        authService.signup(signupRequest);
        return ResponseEntity.ok(Map.of("success", true, "userEmail", signupRequest.getUserEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest loginRequest, HttpServletResponse response) {
//        turnstileVerificationService.verify(
//                loginRequest.getTurnstileToken(),
//                LOGIN_ACTION
//        );
        String turnstileToken = loginRequest.getTurnstileToken();

        if (turnstileToken != null && !turnstileToken.isBlank()) {
            turnstileVerificationService.verify(turnstileToken, LOGIN_ACTION);
        }

        Map<String, String> tokens = authService.login(loginRequest);
        String accessToken = tokens.get("access_token");
        String refreshToken = tokens.get("refresh_token");

        User user = authService.getUser(loginRequest.getUserEmail());

        ResponseCookie accessTokenCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofMillis(
                        jwtTokenProvider.getAccessTokenExpiration()
                ))
                .sameSite("None")
                .build();

        ResponseCookie refreshTokenCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofMillis(
                        jwtTokenProvider.getRefreshTokenExpiration()
                ))
                .sameSite("None")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
        return ResponseEntity.ok(LoginResponse.from(user, accessToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(value = "access_token", required = false) String accessToken,
                                       HttpServletResponse response) {
        if (accessToken != null && !accessToken.isEmpty()) {
            authService.logout(accessToken);
        }
        ResponseCookie deleteAccessToken = ResponseCookie.from("access_token", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("None")
                .build();

        ResponseCookie deleteRefreshToken = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("None")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, deleteAccessToken.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, deleteRefreshToken.toString());
        return ResponseEntity.ok(Map.of("message", "로그아웃 성공"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(value = "refresh_token") String refreshToken,
                                     HttpServletResponse response) {
        String newAccessToken = authService.refreshAccessToken(refreshToken);
        ResponseCookie accessTokenCookie = ResponseCookie.from("access_token", newAccessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofMillis(
                        jwtTokenProvider.getAccessTokenExpiration()
                ))
                .sameSite("None")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        return ResponseEntity.ok(Map.of("message", "토큰 재발급 성공", "access_token", newAccessToken));
    }

    @PostMapping("/signup/extra")
    public ResponseEntity<Void> ExtraSignup(@AuthenticationPrincipal Long userId,
                                            @RequestBody @Valid GoogleExtraRequest request) {
        if (userId == null) {
            throw new UserNotFoundException("유저가 조회되지 않음");
        }

        authService.extraSignup(userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/email")
    public ResponseEntity<String> sendVerificationCode(
            @RequestBody @Valid SendVerificationEmailRequest request
    ) {
        turnstileVerificationService.verify(
                request.getTurnstileToken(),
                EMAIL_VERIFICATION_ACTION
        );

        try {
            emailService.sendVerificationEmail(request);
            return ResponseEntity.ok("전송 완료");
        } catch (Exception exception) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("전송 실패");
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyCode(
            @RequestParam("userEmail") String userEmail,
            @RequestParam("inputCode") String inputCode) {
        if (emailService.verifyEmail(userEmail, inputCode)) {
            return ResponseEntity.ok("인증 성공");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("인증 실패");
        }
    }

    @PostMapping("/find-email")
    public ResponseEntity<Map<String, String>> findEmail(@RequestBody @Valid FindEmailRequest request) {
        String email = authService.findEmail(request.getUserName(), request.getStudentId());
        return ResponseEntity.ok(Map.of("email", email));
    }

    @GetMapping("/email/exists")
    public ResponseEntity<Map<String, Boolean>> existsByEmail(
            @RequestParam("userEmail") String userEmail
    ) {
        return ResponseEntity.ok(Map.of(
                "exists",
                authService.existsByEmail(userEmail)
        ));
    }

    @PostMapping("/find-password")
    public ResponseEntity<Void> findPassword(@RequestBody @Valid FindPasswordRequest request) {
        authService.findPassword(request.getUserEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }
}
