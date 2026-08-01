package kr.it.louter.domain.typing.dto.response;

import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingProblem;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TypingProblemResponse {
    private Long problemId;
    private TypingProblemType problemType;
    private String content;
    private LocalDateTime createdAt;

    public static TypingProblemResponse from(TypingProblem problem) {
        return TypingProblemResponse.builder()
                .problemId(problem.getProblemId())
                .problemType(problem.getProblemType())
                .content(problem.getContent())
                .createdAt(problem.getCreatedAt())
                .build();
    }
}
