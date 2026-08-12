package kr.it.louter.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReadAllNotificationsResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "12")
        int updatedCount
) {
}
