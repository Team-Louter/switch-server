package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.typing.dto.request.TypingProblemRequest;
import kr.it.louter.domain.typing.dto.response.TypingProblemResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingProblem;
import kr.it.louter.domain.typing.exception.TypingProblemNotFoundException;
import kr.it.louter.domain.typing.repository.TypingProblemRepository;
import kr.it.louter.domain.typing.service.TypingProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypingProblemServiceImpl implements TypingProblemService {
    private final TypingProblemRepository problemRepository;

    @Override
    @Transactional
    public TypingProblemResponse createProblem(TypingProblemRequest request) {
        TypingProblem problem = TypingProblem.builder()
                .problemType(request.getProblemType())
                .content(request.getContent())
                .build();

        problemRepository.save(problem);
        return TypingProblemResponse.from(problem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypingProblemResponse> getProblems() {
        return problemRepository.findAll()
                .stream()
                .map(TypingProblemResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypingProblemResponse> getRandomProblems(TypingProblemType type) {
        int limit = ((type == TypingProblemType.DAILY) ? 13 : 3);

        return problemRepository
                .findRandomProblems(type, PageRequest.of(0, limit))
                .stream()
                .map(TypingProblemResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public TypingProblemResponse updateProblem(Long problemId, TypingProblemRequest request) {
        TypingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new TypingProblemNotFoundException("해당 타자연습 문제를 찾을 수 없습니다."));

        problem.setProblemType(request.getProblemType());
        problem.setContent(request.getContent());

        return TypingProblemResponse.from(problem);
    }

    @Override
    @Transactional
    public void deleteProblem(Long problemId) {
        TypingProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new TypingProblemNotFoundException("해당 타자연습 문제를 찾을 수 없습니다."));

        problemRepository.delete(problem);
    }
}
