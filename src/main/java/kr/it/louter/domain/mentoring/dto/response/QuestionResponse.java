package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.Status;
import kr.it.louter.domain.post.dto.response.PostFileResponse;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class QuestionResponse {
    private Long questionId;
    private Long mentoringId;
    private Long userId;
    private Status status;
    private String title;
    private String content;
    private List<MentoringFileResponse> files;
    private LocalDateTime createdAt;

    public static QuestionResponse from(MentoringQuestion question) {
        List<MentoringFileResponse> files = question.getFiles()
                .stream()
                .map(MentoringFileResponse::from)
                .toList();

        return QuestionResponse.builder()
                .questionId(question.getQuestionId())
                .mentoringId(question.getMentoring().getMentoringId())
                .userId(question.getUser().getUserId())
                .status(question.getStatus())
                .title(question.getTitle())
                .content(question.getContent())
                .files(files)
                .createdAt(question.getCreatedAt())
                .build();
    }
}
