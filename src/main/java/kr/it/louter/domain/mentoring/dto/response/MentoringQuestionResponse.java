package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class MentoringQuestionResponse {
    private Long questionId;
    private Long mentoringId;
    private Long userId;
    private String userName;
    private String profileImageUrl;
    private QuestionStatus status;
    private String title;
    private String content;
    private List<MentoringFileResponse> files;
    private LocalDateTime createdAt;

    public static MentoringQuestionResponse from(MentoringQuestion question) {
        return from(question, Function.identity());
    }

    public static MentoringQuestionResponse from(MentoringQuestion question, Function<String, String> fileUrlResolver) {
        List<MentoringFileResponse> files = question.getFiles().stream()
                .map(file -> MentoringFileResponse.from(file, fileUrlResolver))
                .toList();

        return MentoringQuestionResponse.builder()
                .questionId(question.getQuestionId())
                .mentoringId(question.getMentoring().getMentoringId())
                .userId(question.getUser().getUserId())
                .userName(question.getUser().getUserName())
                .profileImageUrl(fileUrlResolver.apply(question.getUser().getProfileImageUrl()))
                .status(question.getStatus())
                .title(question.getTitle())
                .content(question.getContent())
                .files(files)
                .createdAt(question.getCreatedAt())
                .build();
    }
}
