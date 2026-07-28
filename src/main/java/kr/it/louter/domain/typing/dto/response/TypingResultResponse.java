package kr.it.louter.domain.typing.dto.response;

import jakarta.persistence.Column;
import kr.it.louter.domain.typing.entity.TypingResult;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TypingResultResponse {
    private Long resultId;
    private int bestSpeed;
    private BigDecimal accuracy;
    private int elapsedTime;
    private BigDecimal averageSpeed;

    public static TypingResultResponse from(TypingResult result) {
        return TypingResultResponse.builder()
                .resultId(result.getResultId())
                .bestSpeed(result.getBestSpeed())
                .accuracy(result.getAccuracy())
                .elapsedTime(result.getElapsedTime())
                .averageSpeed(result.getAverageSpeed())
                .build();
    }
}
