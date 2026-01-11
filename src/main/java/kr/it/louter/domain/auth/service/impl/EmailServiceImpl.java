package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;
import kr.it.louter.domain.auth.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final Map<String, String> codeMap = new HashMap<>();

    protected String generateCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    @Override
    public String sendVerificationEmail(SendVerificationEmailRequest request) {
        String code = generateCode();
        codeMap.put(request.getUserEmail(), code);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("teamlouter@gmail.com");
            message.setTo(request.getUserEmail());
            message.setSubject("[인증번호: " + code + "] Louter 이메일 인증을 진행해 주세요!");
            message.setText("안녕하세요, Collab 회원님!\n" +
                    "\n" +
                    "Collab 이메일 인증을 위한 코드를 보내드립니다.\n" +
                    "아래 인증 코드를 입력하여 이메일 인증을 완료해주세요.\n" +
                    "\n" +
                    "---------------------------------\n" +
                    "**✨ 인증 코드:  " + code + " ✨**\n" +
                    "---------------------------------\n");

            mailSender.send(message);
            return code;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("전송 중 오류: " + e.getMessage());
        }
    }

    @Override
    public Boolean verifyEmail(String email, String inputCode) {
        String savedCode = codeMap.get(email);
        return savedCode != null && savedCode.equals(inputCode);
    }

}
