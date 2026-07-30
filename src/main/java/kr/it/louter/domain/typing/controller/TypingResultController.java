package kr.it.louter.domain.typing.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingRankingBoardResponse;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.service.TypingResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/typing/results")
public class TypingResultController {
    private final TypingResultService resultService;

    @PostMapping("/{roundId}")
    public TypingResultResponse recordResult(
            @PathVariable Long roundId,
            @RequestBody @Valid TypingResultRequest request
    ) {
        return resultService.recordResult(roundId, request);
    }

    @GetMapping("/previous")
    public TypingResultResponse getPreviousResult() {
        return resultService.getPreviousResult();
    }

    @GetMapping("/rankings/{problemType}")
    public TypingRankingBoardResponse getRanking(@PathVariable TypingProblemType problemType) {
        return resultService.getRanking(problemType);
    }
}
