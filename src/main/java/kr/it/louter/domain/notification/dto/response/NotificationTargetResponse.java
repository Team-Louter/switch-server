package kr.it.louter.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.it.louter.domain.notification.entity.Notification;
import kr.it.louter.domain.notification.entity.NotificationTargetType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "알림 클릭 시 이동할 대상")
public class NotificationTargetResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "COMMENT")
    private NotificationTargetType type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "31")
    private Long id;

    @Schema(description = "상위 대상 ID", nullable = true, example = "20")
    private Long parentId;

    public static NotificationTargetResponse from(Notification notification) {
        if (notification.getTargetType() == null || notification.getTargetId() == null) {
            return null;
        }

        return NotificationTargetResponse.builder()
                .type(notification.getTargetType())
                .id(notification.getTargetId())
                .parentId(notification.getTargetParentId())
                .build();
    }
}
