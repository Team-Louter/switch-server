package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.ProblemRequest;
import kr.it.louter.domain.typing.dto.response.ProblemResponse;
import kr.it.louter.domain.typing.entity.ProblemType;

import java.util.List;

public interface ProblemService {
    ProblemResponse createProblem(ProblemRequest request);

    List<ProblemResponse> getProblems();

    ProblemResponse getProblem(Long problemId);

    List<ProblemResponse> getRandomProblem(ProblemType type);

    ProblemResponse updateProblem(Long problemId, ProblemRequest request);

    void deleteProblem(Long problemId);
}