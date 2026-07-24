package kr.it.louter.domain.notification.controller;

import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
