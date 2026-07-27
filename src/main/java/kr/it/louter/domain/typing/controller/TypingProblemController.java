package kr.it.louter.domain.typing.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.typing.dto.request.TypingProblemRequest;
import kr.it.louter.domain.typing.dto.response.TypingProblemResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.service.TypingProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/typing/problems")
public class TypingProblemController {
    private final TypingProblemService problemService;

    @PostMapping
    public TypingProblemResponse createProblem(@RequestBody @Valid TypingProblemRequest request) {
        return problemService.createProblem(request);
    }

    @GetMapping
    public List<TypingProblemResponse> getProblems() {
        return problemService.getProblems();
    }

    @GetMapping("/practice")
    public List<TypingProblemResponse> getRandomProblems(@RequestParam TypingProblemType type) {
        return problemService.getRandomProblems(type);
    }

    @PutMapping("/{problemId}")
    public TypingProblemResponse updateProblem(
            @PathVariable Long problemId,
            @RequestBody @Valid TypingProblemRequest request
    ) {
        return problemService.updateProblem(problemId, request);
    }

    @DeleteMapping("/{problemId}")
    public void deleteProblem(@PathVariable Long problemId) {
        problemService.deleteProblem(problemId);
    }
}
