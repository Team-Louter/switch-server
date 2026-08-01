package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.entity.NotiType;

import java.util.List;

public interface InAppNotificationService {
    void save(User receiver, NotiType notiType, String title, String content);

    List<NotificationResponse> getNotifications();

    void readNotification(Long notificationId);

    void deleteNotification(Long notificationId);
}
