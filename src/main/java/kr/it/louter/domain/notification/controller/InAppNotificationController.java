package kr.it.louter.domain.notification.controller;

import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/in-app-notifications")
public class InAppNotificationController {
    private final InAppNotificationService inAppNotificationService;

    @GetMapping
    public List<NotificationResponse> getNotifications() {
        return inAppNotificationService.getNotifications();
    }

    @GetMapping("/{notificationId}/read")
    public void readNotification(@PathVariable Long notificationId) {
        inAppNotificationService.readNotification(notificationId);
    }

    @DeleteMapping("/{notificationId}")
    public void deleteNotification(@PathVariable Long notificationId) {
        inAppNotificationService.deleteNotification(notificationId);
    }
}
