package kr.it.louter.domain.typing.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.typing.repository.TypingRoundRepository.TypingRankingProjection;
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

        TypingRound previousRound = roundRepository
                .findFirstByUserAndResultIsNotNullOrderByResultCreatedAtDesc(currentUser)
                .orElseThrow(() -> new TypingRoundNotFoundException("이전 타자연습 기록이 존재하지 않습니다."));

        TypingProblemType problemType = previousRound.getProblemType();

        List<TypingRankingResponse> rankings = createRankings(problemType);

        Integer rank = rankings.stream()
                .filter(ranking -> ranking.getUserId().equals(currentUser.getUserId()))
                .map(TypingRankingResponse::getRank)
                .findFirst()
                .orElse(null);

        Integer totalPracticeCount = roundRepository.countByUser_UserIdAndResultIsNotNull(currentUser.getUserId());

        return TypingResultResponse.from(
                previousRound.getResult(),
                problemType,
                rank,
                totalPracticeCount
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TypingRankingBoardResponse getRanking(TypingProblemType problemType) {
        User currentUser = authService.getCurrentUser();

        List<TypingRankingResponse> rankings = createRankings(problemType);

        List<TypingRankingResponse> topRankings = rankings
                .stream()
                .limit(5)
                .toList();

        TypingRankingResponse myRanking = rankings
                .stream()
                .filter(ranking -> ranking.getUserId().equals(currentUser.getUserId()))
                .findFirst()
                .orElse(null);

        return TypingRankingBoardResponse.builder()
                .problemType(problemType)
                .topRankings(topRankings)
                .myRanking(myRanking)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getTotalPractice() {
        User currentUser = authService.getCurrentUser();

        return roundRepository.countByUser_UserIdAndResultIsNotNull(currentUser.getUserId());
    }

    private List<TypingRankingResponse> createRankings(TypingProblemType problemType) {
        List<TypingRankingProjection> rankingRecords = roundRepository.findBestRankingByProblemType(problemType);

        List<TypingRankingResponse> rankings = new ArrayList<>();

        BigDecimal previousSpeed = null;
        int currentRank = 0;

        for (int i = 0; i < rankingRecords.size(); i++) {

            TypingRankingProjection record = rankingRecords.get(i);

            BigDecimal currentSpeed = record.getAverageSpeed();

            if (previousSpeed == null || previousSpeed.compareTo(currentSpeed) != 0) {
                currentRank = i + 1;
            }

            rankings.add(toRankingResponse(record, currentRank));

            previousSpeed = currentSpeed;
        }

        return rankings;
    }

    private TypingRankingResponse toRankingResponse(
            TypingRankingProjection record,
            int rank
    ) {
        return TypingRankingResponse.builder()
                .rank(rank)
                .userId(record.getUserId())
                .userName(record.getUserName())
                .averageSpeed(record.getAverageSpeed())
                .build();
    }
}
