package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.typing.dto.request.TypingResultRequest;
import kr.it.louter.domain.typing.dto.response.TypingRankingBoardResponse;
import kr.it.louter.domain.typing.dto.response.TypingRankingResponse;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingResult;
import kr.it.louter.domain.typing.entity.TypingRound;
import kr.it.louter.domain.typing.exception.ForbiddenAccessException;
import kr.it.louter.domain.typing.exception.RoundResultAlreadySavedException;
import kr.it.louter.domain.typing.exception.TypingRoundNotFoundException;
import kr.it.louter.domain.typing.repository.TypingResultRepository;
import kr.it.louter.domain.typing.repository.TypingRoundRepository;
import kr.it.louter.domain.typing.service.TypingResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class TypingResultServiceImpl implements TypingResultService {
    private final TypingResultRepository resultRepository;
    private final TypingRoundRepository roundRepository;
    private final AuthService authService;


    @Override
    @Transactional
    public TypingResultResponse recordResult(Long roundId, TypingResultRequest request) {
        User currentUser = authService.getCurrentUser();

        TypingRound round = roundRepository.findById(roundId)
                .orElseThrow(() -> new TypingRoundNotFoundException("해당 타자연습 판을 찾을 수 없습니다."));

        if (!round.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("본인의 타자연습 결과만 저장 가능합니다.");
        }

        if (round.getResult() != null) {
            throw new RoundResultAlreadySavedException("이미 결과가 저장된 타자연습입니다.");
        }

        TypingResult result = TypingResult.builder()
                .accuracy(request.getAccuracy())
                .elapsedTime(request.getElapsedTime())
                .averageSpeed(request.getAverageSpeed())
                .build();

        resultRepository.save(result);

        round.setResult(result);

        return TypingResultResponse.from(result);
    }

    @Override
    @Transactional(readOnly = true)
    public TypingResultResponse getPreviousResult() {
        User currentUser = authService.getCurrentUser();

        TypingRound previousRound = roundRepository.findAll()
                .stream()
                .filter(round -> round.getUser().getUserId().equals(currentUser.getUserId()))
                .filter(round -> round.getResult()!=null)
                .max(Comparator.comparing(round -> round.getResult().getCreatedAt()))
                .orElseThrow(() -> new TypingRoundNotFoundException("이전 타자연습 기록이 존재하지 않습니다."));

        return TypingResultResponse.from(previousRound.getResult());
    }

    @Override
    @Transactional(readOnly = true)
    public TypingRankingBoardResponse getRanking(TypingProblemType problemType) {
        User currentUser = authService.getCurrentUser();

        List<TypingRound> rankingRounds = roundRepository.findAll()
                .stream()
                .filter(round -> round.getProblemType() == problemType)
                .filter(round -> round.getResult() != null)
                .sorted(Comparator.comparing(
                        (TypingRound round) -> round.getResult().getAverageSpeed(), Comparator.reverseOrder()
                ))
                .toList();

        List<TypingRankingResponse> rankings = IntStream.range(0, rankingRounds.size())
                .mapToObj(index -> toRankingResponse(rankingRounds.get(index), index+1))
                .toList();

        List<TypingRankingResponse> topRankings = rankings
                .stream()
                .limit(5)
                .toList();

        TypingRound latestMyRound = rankingRounds.stream()
                .filter(round -> round.getUser().getUserId().equals(currentUser.getUserId()))
                .max(Comparator.comparing(round -> round.getResult().getCreatedAt()))
                .orElse(null);

        TypingRankingResponse myRanking = null;

        if (latestMyRound != null) {
            for (int i = 0; i < rankingRounds.size(); i++) {
                TypingRound rankingRound = rankingRounds.get(i);

                if (rankingRound.getRoundId().equals(latestMyRound.getRoundId())) {
                    myRanking = rankings.get(i);
                    break;
                }
            }
        }

        return TypingRankingBoardResponse.builder()
                .problemType(problemType)
                .topRankings(topRankings)
                .myRanking(myRanking)
                .build();
    }

    private TypingRankingResponse toRankingResponse(
            TypingRound round,
            int rank
    ) {
        return TypingRankingResponse.builder()
                .rank(rank)
                .userId(round.getUser().getUserId())
                .userName(round.getUser().getUserName())
                .averageSpeed(round.getResult().getAverageSpeed())
                .build();
    }
}
