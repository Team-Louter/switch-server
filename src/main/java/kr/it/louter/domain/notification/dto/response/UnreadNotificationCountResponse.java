package kr.it.louter.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record UnreadNotificationCountResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "15")
        long unreadCount
) {
}
