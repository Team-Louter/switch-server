package kr.it.louter.domain.auth.service.impl;

import jakarta.mail.internet.MimeMessage;
import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;
import kr.it.louter.domain.auth.exception.MailSendException;
import kr.it.louter.domain.auth.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final Map<String, String> codeMap = new HashMap<>();

    private static final String FROM_EMAIL = "teamlouter@gmail.com";

    protected String generateCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    @Override
    public String sendVerificationEmail(SendVerificationEmailRequest request) {
        String code = generateCode();
        codeMap.put(request.getUserEmail(), code);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(request.getUserEmail());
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
        } catch (Exception e) {
            e.printStackTrace();
            throw new MailSendException("전송 중 오류: " + e.getMessage());
        }
    }

    @Override
    public Boolean verifyEmail(String email, String inputCode) {
        String savedCode = codeMap.get(email);
        return savedCode != null && savedCode.equals(inputCode);
    }
}
