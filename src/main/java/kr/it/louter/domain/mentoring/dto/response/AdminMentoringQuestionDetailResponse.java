package kr.it.louter.domain.mentoring.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AdminMentoringQuestionDetailResponse {

    private MentoringQuestionResponse question;
    private List<MentoringMessageResponse> messages;
}
