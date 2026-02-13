package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.Status;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QuestionResponse {
    private Long questionId;
    private Long mentoringId;
    private Long userId;
    private Status status;
    private String title;
    private String content;
    private LocalDateTime createdAt;

    public static QuestionResponse from(MentoringQuestion question) {
        return QuestionResponse.builder()
                .questionId(question.getQuestionId())
                .mentoringId(question.getMentoring().getMentoringId())
                .userId(question.getUser().getUserId())
                .status(question.getStatus())
                .title(question.getTitle())
                .content(question.getContent())
                .createdAt(question.getCreatedAt())
                .build();
    }
}
