package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.typing.dto.response.TypingRankingBoardResponse;
import kr.it.louter.domain.typing.dto.response.TypingRankingResponse;
import kr.it.louter.domain.typing.dto.response.TypingResultResponse;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingRound;
import kr.it.louter.domain.typing.exception.TypingRoundNotFoundException;
import kr.it.louter.domain.typing.repository.TypingRoundRepository;
import kr.it.louter.domain.typing.service.TypingResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypingResultServiceImpl implements TypingResultService {
    private final TypingRoundRepository roundRepository;
    private final AuthService authService;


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

        List<TypingRankingResponse> rankings = new ArrayList<>();

        BigDecimal previousSpeed = null;
        int currentRank = 0;

        for (int i = 0; i < rankingRounds.size(); i++) {
            TypingRound round = rankingRounds.get(i);
            BigDecimal currentSpeed = round.getResult().getAverageSpeed();

            if (previousSpeed == null || previousSpeed.compareTo(currentSpeed) != 0) {
                currentRank = i + 1;
            }

            rankings.add(toRankingResponse(round, currentRank));

            previousSpeed = currentSpeed;
        }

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
