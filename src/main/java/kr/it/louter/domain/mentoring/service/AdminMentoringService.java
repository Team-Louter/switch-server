package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorDetailResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorsResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringOverviewResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringQuestionDetailResponse;
import kr.it.louter.domain.mentoring.entity.MentorState;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;

import java.util.List;

public interface AdminMentoringService {
    AdminMentoringOverviewResponse getOverview();

    List<AdminMentoringMentorsResponse> getMentors(String keyword, MentorState state);

    AdminMentoringMentorDetailResponse getMentorDetail(
            Long mentorId,
            String keyword,
            QuestionStatus questionStatus
    );

    AdminMentoringQuestionDetailResponse getQuestionDetail(Long questionId);
}
