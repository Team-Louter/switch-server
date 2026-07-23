package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.typing.dto.request.ProblemRequest;
import kr.it.louter.domain.typing.dto.response.ProblemResponse;
import kr.it.louter.domain.typing.entity.ProblemType;
import kr.it.louter.domain.typing.entity.TypingProblem;
import kr.it.louter.domain.typing.exception.ProblemNotFoundException;
import kr.it.louter.domain.typing.repository.ProblemRepository;
import kr.it.louter.domain.typing.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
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
        TypingProblem problem = TypingProblem.builder()
                .problemType(request.getProblemType())
                .content(request.getContent())
                .build();

        problemRepository.save(problem);
        return ProblemResponse.from(problem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProblemResponse> getProblems() {
        return problemRepository.findAll()
                .stream()
                .map(ProblemResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProblemResponse> getRandomProblems(ProblemType type) {
        int limit = ((type == ProblemType.DAILY) ? 25 : 3);

        return problemRepository
                .findRandomProblems(type, PageRequest.of(0, limit))
                .stream()
                .map(ProblemResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public ProblemResponse updateProblem(Long problemId, ProblemRequest request) {
        TypingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ProblemNotFoundException("해당 타자연습 문제를 찾을 수 없습니다."));

        problem.setProblemType(request.getProblemType());
        problem.setContent(request.getContent());

        return ProblemResponse.from(problem);
    }

    @Override
    @Transactional
    public void deleteProblem(Long problemId) {
        TypingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ProblemNotFoundException("해당 타자연습 문제를 찾을 수 없습니다."));

        problemRepository.delete(problem);
    }
}
