package kr.it.louter.domain.mentoring.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminMentoringOverviewResponse {
    private long attentionMentors;
    private long waitingQuestions;
    private long progressQuestions;
    private long completedQuestions;
}
