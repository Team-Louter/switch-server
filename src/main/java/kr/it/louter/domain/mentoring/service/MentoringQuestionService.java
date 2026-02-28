package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.entity.Status;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MentoringQuestionService {

    QuestionResponse createQuestion(CreateQuestionRequest request, List<MultipartFile> files, User user);

    List<QuestionResponse> getQuestions();

    List<QuestionResponse> getQuestionsByMentee(Long mentoringId, Long userId);

    QuestionResponse getQuestion(Long questionId);

    QuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request);

    void updateStatus(Long questionId, Status status);

    void deleteQuestion(Long questionId);
}
