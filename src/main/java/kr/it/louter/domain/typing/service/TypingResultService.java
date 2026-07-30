package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;

public interface TypingResultService {
    TypingResultResponse recordResult(Long roundId, TypingResultRequest request);

    TypingResultResponse getPreviousResult(Long userId);


}
