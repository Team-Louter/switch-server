package kr.it.louter.domain.auth.service.impl;

import jakarta.mail.internet.MimeMessage;
import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;
import kr.it.louter.domain.auth.exception.MailSendException;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.auth.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final RedisService redisService;

    private static final String FROM_EMAIL = "teamlouter@gmail.com";
    private static final long EMAIL_CODE_TTL = 5 * 60 * 1000L;
    private static final String EMAIL_CODE_PREFIX = "email:verify:signup:";
    private static final String RECOVERY_EMAIL_CODE_PREFIX = "email:verify:recovery:";

    protected String generateCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    @Override
    public String sendVerificationEmail(
            SendVerificationEmailRequest request
    ) {
        String email = request.getUserEmail();

        return sendVerificationCode(
                email,
                EMAIL_CODE_PREFIX + email
        );
    }

    @Override
    public void sendRecoveryEmailVerification(
            Long userId,
            String recoveryEmail
    ) {
        sendVerificationCode(
                recoveryEmail,
                recoveryEmailKey(userId, recoveryEmail)
        );
    }

    @Override
    public Boolean verifyEmail(
            String email,
            String inputCode
    ) {
        return verifyCode(
                EMAIL_CODE_PREFIX + email,
                inputCode
        );
    }

    @Override
    public boolean verifyRecoveryEmail(
            Long userId,
            String recoveryEmail,
            String inputCode
    ) {
        return verifyCode(
                recoveryEmailKey(userId, recoveryEmail),
                inputCode
        );
    }

    @Override
    public void sendPasswordResetEmail(String userEmail, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(userEmail);
            helper.setSubject("Louter 비밀번호 재설정");

            Context context = new Context();
            context.setVariable("resetLink", "https://switch.louter.site/auth/reset-password?token=" + token);

            String html = templateEngine.process("resetPassword", context);
            helper.setText(html, true);
            helper.addInline("image", new ClassPathResource("static/Louter.png"));

            mailSender.send(message);
        } catch (Exception e) {
            throw new MailSendException("전송 중 오류: " + e.getMessage());
        }
    }

    @Override
    public void sendNotificationEmail(String userEmail, String title, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(userEmail);
            helper.setSubject("Louter 알림 - " + createMailTitle(title));
            helper.setText(createMailContent(content), false);
            mailSender.send(message);
        } catch (Exception e) {
            throw new MailSendException("알림 메일 전송 중 오류: " + e.getMessage());
        }
    }

    private String createMailTitle(String title) {
        if (title == null || title.isBlank()) {
            return "새 알림이 있습니다.";
        }
        return title;
    }

    private String createMailContent(String content) {
        int maxLength = 300;
        if (content == null || content.isBlank()) {
            return "새 알림이 있습니다.";
        }
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength - 3) + "...";
    }

    private String sendVerificationCode(String recipient, String redisKey) {
        String code = generateCode();

        redisService.setRefreshToken(
                redisKey,
                code,
                EMAIL_CODE_TTL
        );

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(recipient);
            helper.setSubject("Louter 이메일 인증코드 : " + code);

            Context context = new Context();
            context.setVariable("code", code);

            String html = templateEngine.process("verify", context);
            helper.setText(html, true);

            helper.addInline(
                    "image",
                    new ClassPathResource("static/Louter.png")
            );

            mailSender.send(message);
            return code;
        } catch (Exception exception) {
            redisService.deleteRefreshToken(redisKey);

            throw new MailSendException(
                    "전송 중 오류: " + exception.getMessage()
            );
        }
    }

    private boolean verifyCode(
            String redisKey,
            String inputCode
    ) {
        String savedCode =
                redisService.getRefreshToken(redisKey);

        if (savedCode == null) {
            return false;
        }

        if (!savedCode.equals(inputCode)) {
            return false;
        }

        redisService.deleteRefreshToken(redisKey);
        return true;
    }

    private String recoveryEmailKey(
            Long userId,
            String recoveryEmail
    ) {
        return RECOVERY_EMAIL_CODE_PREFIX
                + userId
                + ":"
                + recoveryEmail;
    }
}
