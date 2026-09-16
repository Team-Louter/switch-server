package kr.it.louter.domain.point.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
@Builder
public class PointHistoryPageResponse {
    private Integer currentPoint;
    private Page<PointHistoryResponse> histories;

    public static PointHistoryPageResponse of(
            int currentPoint,
            Page<PointHistoryResponse> histories
    ) {
        return PointHistoryPageResponse.builder()
                .currentPoint(currentPoint)
                .histories(histories)
                .build();
    }
}
