package kr.it.louter.domain.mentoring.controller;

import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring/questions")
public class MentoringQuestionController {

    private final MentoringQuestionService mentoringQuestionService;

    @PostMapping
    public QuestionResponse createQuestion(
            @RequestBody CreateQuestionRequest request,
            @RequestPart List<MultipartFile> files) {
        return mentoringQuestionService.createQuestion(request, files);
    }

    @GetMapping
    public List<QuestionResponse> getQuestions() {
        return mentoringQuestionService.getQuestions();
    }

    @GetMapping("/{questionId}")
    public QuestionResponse getQuestion(@PathVariable Long questionId) {
        return mentoringQuestionService.getQuestion(questionId);
    }

    @PutMapping("/{questionId}")
    public QuestionResponse updateQuestion(
            @PathVariable Long questionId,
            @RequestBody UpdateQuestionRequest request
    ) {
        return mentoringQuestionService.updateQuestion(questionId, request);
    }

    @DeleteMapping("/{questionId}")
    public void deleteQuestion(@PathVariable Long questionId) {
        mentoringQuestionService.deleteQuestion(questionId);
    }
}
