package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingRankingBoardResponse;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;

public interface TypingResultService {
    TypingResultResponse recordResult(Long roundId, TypingResultRequest request);

    TypingResultResponse getPreviousResult(Long userId);

    TypingRankingBoardResponse getRanking(Long userId, TypingProblemType problemType);
}
