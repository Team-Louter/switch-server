package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.TypingProblemType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TypingRankingResponse {
    private int rank;
    private Long userId;
    private String userName;
    private BigDecimal averageSpeed;
}
