package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.dto.response.TypingRoundResponse;
import kr.it.louter.domain.typing.entity.TypingProblem;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingResult;
import kr.it.louter.domain.typing.entity.TypingRound;
import kr.it.louter.domain.typing.exception.ForbiddenAccessException;
import kr.it.louter.domain.typing.exception.RoundResultAlreadySavedException;
import kr.it.louter.domain.typing.exception.TypingProblemNotFoundException;
import kr.it.louter.domain.typing.exception.TypingRoundNotFoundException;
import kr.it.louter.domain.typing.repository.TypingProblemRepository;
import kr.it.louter.domain.typing.repository.TypingResultRepository;
import kr.it.louter.domain.typing.repository.TypingRoundRepository;
import kr.it.louter.domain.typing.service.TypingRoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class TypingRoundServiceImpl implements TypingRoundService {
    private final TypingRoundRepository roundRepository;
    private final AuthService authService;
    private final TypingProblemRepository problemRepository;
    private final TypingResultRepository resultRepository;
    private final PointService pointService;

    @Override
    @Transactional
    public TypingRoundResponse startRound(TypingProblemType problemType) {
        User currentUser = authService.getCurrentUser();

        int limit = (problemType == TypingProblemType.DAILY) ? 13 : 3;

        List<TypingProblem> problems = problemRepository.findRandomProblems(
                problemType,
                PageRequest.of(0, limit)
        );

        if (problems.isEmpty()) {
            throw new TypingProblemNotFoundException("출제할 타자연습 문제가 존재하지 않습니다.");
        }

        List<TypingProblem> finalProblems = new ArrayList<>(problems);

        while (finalProblems.size() < limit) {
            int randomIndex = ThreadLocalRandom.current()
                    .nextInt(problems.size());

            finalProblems.add(problems.get(randomIndex));
        }

        TypingRound round = TypingRound.builder()
                .user(currentUser)
                .problems(finalProblems)
                .problemType(problemType)
                .build();

        roundRepository.save(round);

        return TypingRoundResponse.from(round);
    }

    @Override
    @Transactional
    public TypingResultResponse completeRound(Long roundId, TypingResultRequest request) {
        User currentUser = authService.getCurrentUser();

        TypingRound round = roundRepository.findById(roundId)
                .orElseThrow(() -> new TypingRoundNotFoundException("해당 타자연습 판을 찾을 수 없습니다."));

        if (!round.getUser().getUserId()
                .equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("본인의 타자연습만 완료할 수 있습니다.");
        }

        if (round.getResult() != null) {
            throw new RoundResultAlreadySavedException("이미 완료된 타자연습입니다.");
        }

        TypingResult result = TypingResult.builder()
                .accuracy(request.getAccuracy())
                .elapsedTime(request.getElapsedTime())
                .averageSpeed(request.getAverageSpeed())
                .build();

        resultRepository.save(result);
        round.setResult(result);
        pointService.grantPoint(
                currentUser.getUserId(),
                PointType.TYPING_COMPLETED,
                result.getResultId()
        );

        return TypingResultResponse.from(result);
    }
}
