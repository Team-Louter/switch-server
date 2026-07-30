package kr.it.louter.domain.typing.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.dto.response.TypingRoundResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.service.TypingRoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/typing/rounds")
public class TypingRoundController {
    private final TypingRoundService roundService;

    @PostMapping("/{problemType}")
    public TypingRoundResponse startRound(@PathVariable TypingProblemType problemType) {
        return roundService.startRound(problemType);
    }

    @PostMapping("/{roundId}/complete")
    public TypingResultResponse completeRound(
            @PathVariable Long roundId,
            @RequestBody @Valid TypingResultRequest request
    ) {
        return roundService.completeRound(roundId, request);
    }
}
