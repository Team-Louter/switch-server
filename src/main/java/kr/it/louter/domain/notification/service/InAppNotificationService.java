package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.entity.NotiType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InAppNotificationService {
    void save(
            User receiver,
            NotiType notiType,
            String title,
            String content,
            NotificationContext context
    );

    Page<NotificationResponse> getNotifications(Pageable pageable);

    void readNotification(Long notificationId);

    void unreadNotification(Long notificationId);

    int readAllNotifications();

    long getUnreadCount();

    void deleteNotification(Long notificationId);
}
