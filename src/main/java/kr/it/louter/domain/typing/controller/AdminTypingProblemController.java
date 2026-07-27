package kr.it.louter.domain.typing.controller;

import kr.it.louter.domain.typing.dto.response.TypingProblemResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.service.TypingProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/typing/problems")
public class AdminTypingProblemController {
    private final TypingProblemService problemService;

    @GetMapping("/practice")
    public List<TypingProblemResponse> getRandomProblems(@RequestParam TypingProblemType type) {
        return problemService.getRandomProblems(type);
    }
}
