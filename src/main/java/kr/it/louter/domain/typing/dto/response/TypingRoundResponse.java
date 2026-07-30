package kr.it.louter.domain.typing.dto.response;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.typing.entity.TypingProblem;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingResult;
import kr.it.louter.domain.typing.entity.TypingRound;
import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class TypingRoundResponse {
    private Long roundId;
    private Long userId;
    private List<TypingProblemResponse> problems;
    private Long resultId;
    private TypingProblemType problemType;

    public static TypingRoundResponse from(TypingRound round) {
        return TypingRoundResponse.builder()
                .roundId(round.getRoundId())
                .userId(round.getUser().getUserId())
                .problems(
                        round.getProblems()
                                .stream()
                                .map(TypingProblemResponse::from)
                                .toList()
                )
                .resultId(round.getResult() != null ? round.getResult().getResultId() : null)
                .problemType(round.getProblemType())
                .build();
    }
}
