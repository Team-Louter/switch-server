package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.ProblemRequest;
import kr.it.louter.domain.typing.dto.response.ProblemResponse;

import java.util.List;

public interface ProblemService {
    ProblemResponse createProblem(ProblemRequest request);

    List<ProblemResponse> getProblems();

    ProblemResponse getProblem(Long problemId);

    ProblemResponse updateProblem(Long problemId);

    void deleteProblem(Long problemId);
}