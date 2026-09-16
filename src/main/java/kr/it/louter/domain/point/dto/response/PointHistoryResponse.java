package kr.it.louter.domain.point.dto.response;

import kr.it.louter.domain.point.entity.PointHistory;
import kr.it.louter.domain.point.entity.PointType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Builder
public class PointHistoryResponse {
    private static final ZoneId RESPONSE_ZONE_ID = ZoneId.of("Asia/Seoul");

    private Long pointHistoryId;
    private PointType pointType;
    private String itemName;
    private String category;
    private Integer amount;
    private OffsetDateTime occurredAt;

    public static PointHistoryResponse from(PointHistory history) {
        PointType pointType = history.getPointType();
        String description = history.getDescription();
        String itemName = description == null || description.isBlank()
                ? pointType.getDisplayName()
                : description;

        return PointHistoryResponse.builder()
                .pointHistoryId(history.getPointHistoryId())
                .pointType(pointType)
                .itemName(itemName)
                .category(pointType.getCategory())
                .amount(history.getAmount())
                .occurredAt(toOffsetDateTime(history.getOccurredAt()))
                .build();
    }

    private static OffsetDateTime toOffsetDateTime(LocalDateTime occurredAt) {
        if (occurredAt == null) {
            return null;
        }

        return occurredAt.atZone(RESPONSE_ZONE_ID).toOffsetDateTime();
    }
}
