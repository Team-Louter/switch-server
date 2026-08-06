package kr.it.louter.domain.mentoring.dto.response;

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
    private List<String> mentoringNames;
    private long allQuestions;
    private long waitingAnswers;
    private long progressQuestions;
    private long completedQuestions;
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
        private QuestionStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime lastAnsweredAt;
    }
}
