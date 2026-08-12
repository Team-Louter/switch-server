package kr.it.louter.domain.notification.controller;

import io.swagger.v3.oas.annotations.Operation;
import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.dto.response.ReadAllNotificationsResponse;
import kr.it.louter.domain.notification.dto.response.UnreadNotificationCountResponse;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/in-app-notifications")
public class InAppNotificationController {
    private final InAppNotificationService inAppNotificationService;

    @GetMapping
    @Operation(
            summary = "인앱 알림 목록 조회",
            description = "기본 크기는 20개이며 createdAt DESC, notificationId DESC로 정렬됩니다. "
                    + "날짜는 Asia/Seoul 기준 ISO 8601 offset을 포함합니다."
    )
    public Page<NotificationResponse> getNotifications(
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = {"createdAt", "notificationId"},
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return inAppNotificationService.getNotifications(pageable);
    }

    @GetMapping("/unread-count")
    @Operation(summary = "미확인 알림 개수 조회")
    public UnreadNotificationCountResponse getUnreadCount() {
        return new UnreadNotificationCountResponse(
                inAppNotificationService.getUnreadCount()
        );
    }

    @PutMapping("/read-all")
    @Operation(summary = "모든 미확인 알림 읽음 처리")
    public ReadAllNotificationsResponse readAllNotifications() {
        return new ReadAllNotificationsResponse(
                inAppNotificationService.readAllNotifications()
        );
    }

    @PutMapping("/{notificationId}/read")
    @Operation(summary = "개별 알림 읽음 처리")
    public void readNotification(@PathVariable Long notificationId) {
        inAppNotificationService.readNotification(notificationId);
    }

    @PutMapping("/{notificationId}/unread")
    @Operation(summary = "개별 알림 읽지 않음 처리")
    public void unreadNotification(@PathVariable Long notificationId) {
        inAppNotificationService.unreadNotification(notificationId);
    }

    @DeleteMapping("/{notificationId}")
    public void deleteNotification(@PathVariable Long notificationId) {
        inAppNotificationService.deleteNotification(notificationId);
    }
}
