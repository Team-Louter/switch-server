package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.mentoring.entity.MentorState;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AdminMentoringMentorDetailResponse {
    private Long mentorId;
    private String mentorName;
    private String profileImageUrl;
    private List<Major> majors;

    private Integer allQuestions;
    private Integer waitingAnswers;
    private LocalDateTime recentActivity;
    private MentorState state;

    private List<Question> questions;

    @Getter
    @Builder
    public static class Question {
        private Long questionId;
        private String title;
        private Long writerId;
        private String writerName;
        private String writerProfileImageUrl;
        private LocalDateTime createdAt;
        private LocalDateTime lastAnsweredAt;
        private QuestionStatus status;

    }
}
