package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.Notification;
import kr.it.louter.domain.notification.exception.NotificationNotFoundException;
import kr.it.louter.domain.notification.repository.NotiRepository;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications() {
        User currentUser = authService.getCurrentUser();

        return notiRepository.findAllByUser_UserIdOrderByCreatedAtDesc(currentUser.getUserId())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public void readNotification(Long notificationId) {
        User currentUser = authService.getCurrentUser();

        Notification notification = notiRepository.findByNotificationIdAndUser_UserId(notificationId, currentUser.getUserId())
                .orElseThrow(() -> new NotificationNotFoundException("해당 알림을 찾을 수 없습니다."));

        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        User currentUser = authService.getCurrentUser();

        Notification notification = notiRepository.findByNotificationIdAndUser_UserId(notificationId, currentUser.getUserId())
                .orElseThrow(() -> new NotificationNotFoundException("해당 알림을 찾을 수 없습니다."));
        notiRepository.delete(notification);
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
