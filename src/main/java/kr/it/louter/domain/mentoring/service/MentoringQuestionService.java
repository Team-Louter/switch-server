package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringQuestionResponse;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;

import java.util.List;

public interface MentoringQuestionService {

    MentoringQuestionResponse createQuestion(CreateQuestionRequest request);

    List<MentoringQuestionResponse> getQuestions();

    List<MentoringQuestionResponse> getQuestionsByMentee(Long mentoringId, Long userId);

    MentoringQuestionResponse getQuestion(Long questionId);

    MentoringQuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request);

    void updateStatus(Long questionId, QuestionStatus status);

    void deleteQuestion(Long questionId);
}
