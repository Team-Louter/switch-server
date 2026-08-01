package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;

public interface EmailService {
    String sendVerificationEmail(SendVerificationEmailRequest request);

    Boolean verifyEmail(String email, String inputCode);

    void sendPasswordResetEmail(String userEmail, String token);

    void sendNotificationEmail(String userEmail, String title, String content);
}
