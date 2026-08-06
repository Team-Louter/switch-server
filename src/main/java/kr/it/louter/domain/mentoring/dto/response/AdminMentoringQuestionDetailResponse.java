package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.MentoringType;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AdminMentoringQuestionDetailResponse {
    private Long questionId;
    private String title;
    private QuestionStatus status;
    private List<Thread> threads;

    @Getter
    @Builder
    public static class Thread {
        private Long id;
        private MentoringType type;
        private Long writerId;
        private String writerName;
        private String writerProfileImageUrl;
        private Role writerRole;
        private String content;
        private LocalDateTime createdAt;
        private List<MentoringFileResponse> files;
    }
}
