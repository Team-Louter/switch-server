package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MentoringQuestionService {

    QuestionResponse createQuestion(CreateQuestionRequest request, List<MultipartFile> files);

    List<QuestionResponse> getQuestions();

    QuestionResponse getQuestion(Long questionId);

    QuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request);

    void deleteQuestion(Long questionId);
}
