package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.typing.dto.request.ProblemRequest;
import kr.it.louter.domain.typing.dto.response.ProblemResponse;
import kr.it.louter.domain.typing.repository.ProblemRepository;
import kr.it.louter.domain.typing.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemServiceImpl implements ProblemService {
    private final ProblemRepository problemRepository;

    @Override
    @Transactional
    public ProblemResponse createProblem(ProblemRequest request) {

    }

    @Override
    @Transactional
    public List<ProblemResponse> getProblems() {

    }

    @Override
    @Transactional
    public ProblemResponse getProblem(Long problemId) {

    }

    @Override
    @Transactional
    public ProblemResponse updateProblem(Long problemId, ProblemRequest request) {

    }

    @Override
    @Transactional
    public void deleteProblem(Long problemId) {

    }
}
