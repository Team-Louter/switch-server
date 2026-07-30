package kr.it.louter.domain.typing.service;

import kr.it.louter.domain.typing.dto.request.TypingProblemRequest;
import kr.it.louter.domain.typing.dto.response.TypingProblemResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;

import java.util.List;

public interface TypingProblemService {
    TypingProblemResponse createProblem(TypingProblemRequest request);

    List<TypingProblemResponse> getProblems();

    List<TypingProblemResponse> getRandomProblems(TypingProblemType type);

    TypingProblemResponse updateProblem(Long problemId, TypingProblemRequest request);

    void deleteProblem(Long problemId);
}