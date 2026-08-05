package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentorState;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminMentoringMentorsResponse {
    private Integer allQuestions;
    private Integer waitingAnswers;
    private Integer recentActivity;
    private MentorState state;
}
