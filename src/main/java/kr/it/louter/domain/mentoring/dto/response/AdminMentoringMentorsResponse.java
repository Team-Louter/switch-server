package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentorState;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AdminMentoringMentorsResponse {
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
}
