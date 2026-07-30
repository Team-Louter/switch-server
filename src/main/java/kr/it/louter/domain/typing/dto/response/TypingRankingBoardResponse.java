package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.TypingProblemType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TypingRankingBoardResponse {
    private TypingProblemType problemType;
    private List<TypingRankingResponse> topRankings;
    private TypingRankingResponse myBestRanking;
}
