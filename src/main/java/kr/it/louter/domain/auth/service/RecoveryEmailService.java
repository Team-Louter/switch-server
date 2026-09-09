package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.SendRecoveryEmailVerificationRequest;
import kr.it.louter.domain.auth.dto.request.SetRecoveryEmailPasswordRequest;
import kr.it.louter.domain.auth.dto.request.VerifyRecoveryEmailRequest;
import org.springframework.transaction.annotation.Transactional;

public interface RecoveryEmailService {
    void sendVerificationCode(Long userId, SendRecoveryEmailVerificationRequest request);

    void verifyAndRegister(Long userId, VerifyRecoveryEmailRequest request);

    void setPassword(Long userId, SetRecoveryEmailPasswordRequest request);
}
