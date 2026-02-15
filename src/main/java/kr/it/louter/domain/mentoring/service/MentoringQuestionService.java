package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;

import java.util.List;

public interface MentoringQuestionService {

    QuestionResponse createQuestion(CreateQuestionRequest request);

    List<QuestionResponse> getQuestions();

    QuestionResponse getQuestion(Long questionId);

    QuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request);

    void deleteQuestion(Long questionId);
}
