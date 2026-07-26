package kr.it.louter.domain.typing.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.typing.dto.request.ProblemRequest;
import kr.it.louter.domain.typing.dto.response.ProblemResponse;
import kr.it.louter.domain.typing.entity.ProblemType;
import kr.it.louter.domain.typing.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/problems")
public class ProblemController {
    private final ProblemService problemService;

    @PostMapping
    public ProblemResponse createProblem(@RequestBody @Valid ProblemRequest request) {
        return problemService.createProblem(request);
    }

    @GetMapping
    public List<ProblemResponse> getProblems() {
        return problemService.getProblems();
    }

    @GetMapping("/practice")
    public List<ProblemResponse> getRandomProblems(@RequestParam ProblemType type) {
        return problemService.getRandomProblems(type);
    }

    @PutMapping("/{problemId}")
    public ProblemResponse updateProblem(
            @PathVariable Long problemId,
            @RequestBody @Valid ProblemRequest request
    ) {
        return problemService.updateProblem(problemId, request);
    }

    @DeleteMapping("/{problemId}")
    public void deleteProblem(@PathVariable Long problemId) {
        problemService.deleteProblem(problemId);
    }
}
