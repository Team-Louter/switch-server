package kr.it.louter.domain.typing.controller;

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

    @GetMapping("/previous")
    public TypingResultResponse getPreviousResult() {
        return resultService.getPreviousResult();
    }

    @GetMapping("/rankings/{problemType}")
    public TypingRankingBoardResponse getRanking(@PathVariable TypingProblemType problemType) {
        return resultService.getRanking(problemType);
    }

    @GetMapping("/count")
    public Integer getTotalPractice() {
        return resultService.getTotalPractice();
    }
}
