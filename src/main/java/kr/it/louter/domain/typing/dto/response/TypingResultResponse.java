package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingResult;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TypingResultResponse {
    private Long resultId;
    private BigDecimal accuracy;
    private Integer elapsedTime;
    private BigDecimal averageSpeed;
    private TypingProblemType problemType;
    private Integer rank;
    private Integer totalPracticeCount;

    public static TypingResultResponse from(TypingResult result) {
        return TypingResultResponse.builder()
                .resultId(result.getResultId())
                .accuracy(result.getAccuracy())
                .elapsedTime(result.getElapsedTime())
                .averageSpeed(result.getAverageSpeed())
                .build();
    }

    public static TypingResultResponse from(
            TypingResult result,
            TypingProblemType problemType,
            Integer rank,
            Integer totalPracticeCount
    ) {
        return TypingResultResponse.builder()
                .resultId(result.getResultId())
                .accuracy(result.getAccuracy())
                .elapsedTime(result.getElapsedTime())
                .averageSpeed(result.getAverageSpeed())
                .problemType(problemType)
                .rank(rank)
                .totalPracticeCount(totalPracticeCount)
                .build();
    }
}
