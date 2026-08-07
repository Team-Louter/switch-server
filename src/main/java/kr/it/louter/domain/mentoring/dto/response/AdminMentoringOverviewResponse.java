package kr.it.louter.domain.mentoring.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminMentoringOverviewResponse {
    private Integer attentionMentors;
    private Integer waitingQuestions;
    private Integer progressQuestions;
    private Integer completedQuestions;
}
