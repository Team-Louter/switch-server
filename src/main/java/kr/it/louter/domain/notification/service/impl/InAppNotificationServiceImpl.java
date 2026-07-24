package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.Notification;
import kr.it.louter.domain.notification.repository.NotiRepository;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InAppNotificationServiceImpl implements InAppNotificationService {
    private final NotiRepository notiRepository;
    private final AuthService authService;
    private static final int MAX_CONTENT_LENGTH= 300;

    @Override
    @Transactional
    public void save(User receiver, NotiType notiType, String title, String content) {
        if (receiver == null ) {
            log.debug("푸시 발송 생략 - 수신자 없음");
            return;
        }

        Notification notification = Notification.builder()
                .user(receiver)
                .notiType(notiType)
                .title(title)
                .content(createContent(content))
                .build();

        notiRepository.save(notification);
    }

    private String createContent(String content) {
        if (content == null || content.isBlank()) {
            return "새 알림이 있습니다.";
        }

        if (content.length() <= MAX_CONTENT_LENGTH) {
            return content;
        }

        return content.substring(0, MAX_CONTENT_LENGTH - 3) + "...";
    }
}
