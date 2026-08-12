package kr.it.louter.domain.notification.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.Notification;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.function.Function;

@Getter
@Builder
@Schema(description = "인앱 알림 응답")
public class NotificationResponse {
    private static final ZoneId RESPONSE_ZONE = ZoneId.of("Asia/Seoul");

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long notificationId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "COMMENT")
    private NotiType notiType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "새 댓글이 달렸습니다.")
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "집가고 싶다")
    private String content;

    @Schema(description = "알림 발생 사용자. 시스템 알림과 기존 알림은 null", nullable = true)
    private NotificationActorResponse actor;

    @Schema(description = "화면 이동 대상. 이동 대상이 없거나 기존 알림이면 null", nullable = true)
    private NotificationTargetResponse target;

    @JsonProperty("isRead")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean isRead;

    @Schema(
            description = "읽은 시각. 읽지 않은 알림은 null. Asia/Seoul offset 사용",
            type = "string",
            format = "date-time",
            nullable = true,
            example = "2026-08-12T19:00:00+09:00"
    )
    private OffsetDateTime readAt;

    @Schema(
            description = "생성 시각. Asia/Seoul offset 사용",
            requiredMode = Schema.RequiredMode.REQUIRED,
            type = "string",
            format = "date-time",
            example = "2026-08-12T19:00:00+09:00"
    )
    private OffsetDateTime createdAt;

    public static NotificationResponse from(
            Notification notification,
            Function<String, String> fileUrlResolver,
            String defaultProfileKey
    ) {
        return NotificationResponse.builder()
                .notificationId(notification.getNotificationId())
                .notiType(notification.getNotiType())
                .title(notification.getTitle())
                .content(notification.getContent())
                .actor(NotificationActorResponse.from(
                        notification,
                        fileUrlResolver,
                        defaultProfileKey
                ))
                .target(NotificationTargetResponse.from(notification))
                .isRead(notification.getIsRead())
                .readAt(toOffsetDateTime(notification.getReadAt()))
                .createdAt(toOffsetDateTime(notification.getCreatedAt()))
                .build();
    }

    private static OffsetDateTime toOffsetDateTime(LocalDateTime value) {
        if (value == null) {
            return null;
        }

        return value.atZone(RESPONSE_ZONE).toOffsetDateTime();
    }
}
