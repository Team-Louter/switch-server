package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.EmailService;
import kr.it.louter.domain.notification.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationServiceImpl implements EmailNotificationService {
    private final EmailService emailService;

    @Override
    public void send(User receiver, String title, String content) {
        if (receiver == null) {
            log.debug("메일 알림 생략 - 수신자 없음");
            return;
        }

        String userEmail = receiver.getUserEmail();
        if (userEmail == null || userEmail.isBlank()) {
            log.debug("메일 알림 생략 - 이메 없음, userName={}", receiver.getUserEmail());
            return;
        }

        try{
            emailService.sendNotificationEmail(userEmail, title, content);
        } catch(Exception e) {
            log.warn("메일 알림 발송 실패 - userName={}, email={}, message={}", receiver.getUserName(), userEmail, e.getMessage());
        }
    }
}
