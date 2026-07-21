package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.ProblemType;
import kr.it.louter.domain.typing.entity.TypingProblem;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ProblemResponse {
    private Long problemId;
    private ProblemType problemType;
    private String content;
    private LocalDateTime createdAt;

    public static ProblemResponse from(TypingProblem problem) {
        return ProblemResponse.builder()
                .problemId(problem.getProblemId())
                .problemType(problem.getProblemType())
                .content(problem.getContent())
                .createdAt(problem.getCreatedAt())
                .build();
    }
}
