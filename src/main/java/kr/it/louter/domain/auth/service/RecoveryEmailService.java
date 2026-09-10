package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.SendRecoveryEmailVerificationRequest;
import kr.it.louter.domain.auth.dto.request.VerifyRecoveryEmailRequest;

public interface RecoveryEmailService {
    void sendVerificationCode(Long userId, SendRecoveryEmailVerificationRequest request);

    void verifyAndRegister(Long userId, VerifyRecoveryEmailRequest request);
}
