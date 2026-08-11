package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.dto.response.TypingRoundResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;

public interface TypingRoundService {
    TypingRoundResponse startRound(TypingProblemType problemType);

    TypingResultResponse completeRound(Long roundId, TypingResultRequest request);
}
