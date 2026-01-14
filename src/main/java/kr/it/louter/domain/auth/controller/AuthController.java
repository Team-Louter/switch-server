package kr.it.louter.domain.auth.controller;

import jakarta.servlet.http.HttpServletResponse;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.dto.request.GoogleExtraRequest;
import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.dto.response.LoginResponse;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final EmailService emailService;

    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<Object> signup(@RequestBody SignupRequest signupRequest) {
        authService.signup(signupRequest);
        return ResponseEntity.ok(Map.of("success", true, "userEmail", signupRequest.getUserEmail()));
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        String token = authService.login(loginRequest);
        User user = authService.getUser(loginRequest.getUserEmail());

        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("None")
                .build();

        response.setHeader(org.springframework.http.HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.ok(LoginResponse.from(user, token));
    }

    // Google OAuth 추가 회원 가입
    @PostMapping("/signup/extra")
    public ResponseEntity<Void> ExtraSignup(@AuthenticationPrincipal Long userId,
                                            @RequestBody GoogleExtraRequest request) {
        if (userId == null) {
            throw new UserNotFoundException("유저가 조회되지 않음");
        }

        authService.extraSignup(userId, request);
        return ResponseEntity.ok().build();
    }

    // 이메일 전송
    @GetMapping("/email")
    public ResponseEntity<String> sendVerificationCode(
            @RequestParam("userEmail") String userEmail) {
        try {
            SendVerificationEmailRequest emailRequest = new SendVerificationEmailRequest();
            emailRequest.setUserEmail(userEmail);

            emailService.sendVerificationEmail(emailRequest);

            return ResponseEntity.ok("전송 완료");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("전송 실패: " + e.getMessage());
        }
    }

    // 이메일 인증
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
}
