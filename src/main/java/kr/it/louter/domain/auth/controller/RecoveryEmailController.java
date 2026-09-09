package kr.it.louter.domain.auth.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.auth.dto.request.SendRecoveryEmailVerificationRequest;
import kr.it.louter.domain.auth.dto.request.SetRecoveryEmailPasswordRequest;
import kr.it.louter.domain.auth.dto.request.VerifyRecoveryEmailRequest;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.service.RecoveryEmailService;
import kr.it.louter.domain.auth.service.TurnstileVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/recovery-email")
public class RecoveryEmailController {
    private static final String EMAIL_VERIFICATION_ACTION = "email_verification";

    private final RecoveryEmailService recoveryEmailService;
    private final TurnstileVerificationService turnstileVerificationService;

    @PostMapping("/verification")
    public ResponseEntity<Void> sendVerificationCode(@AuthenticationPrincipal Long userId,
                                                     @RequestBody @Valid SendRecoveryEmailVerificationRequest request) {
        validateUserId(userId);

        turnstileVerificationService.verify(request.getTurnstileToken(), EMAIL_VERIFICATION_ACTION);
        recoveryEmailService.sendVerificationCode(userId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verification/confirm")
    public ResponseEntity<Void> verifyAndRegister(@AuthenticationPrincipal Long userId,
                                                  @RequestBody @Valid VerifyRecoveryEmailRequest request) {
        validateUserId(userId);
        recoveryEmailService.verifyAndRegister(userId, request);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/password")
    public ResponseEntity<Void> setPassword(@AuthenticationPrincipal Long userId,
                                            @RequestBody @Valid SetRecoveryEmailPasswordRequest request
    ) {
        validateUserId(userId);

        recoveryEmailService.setPassword(userId, request);
        return ResponseEntity.ok().build();
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new UserNotFoundException("로그인한 사용자를 확인할 수 없습니다.");
        }
    }
}
