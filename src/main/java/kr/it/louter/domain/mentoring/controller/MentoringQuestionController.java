package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringQuestionResponse;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring/questions")
public class MentoringQuestionController {

    private final MentoringQuestionService mentoringQuestionService;

    @PostMapping
    public MentoringQuestionResponse createQuestion(
            @RequestBody @Valid CreateQuestionRequest request) {
        return mentoringQuestionService.createQuestion(request);
    }

    @PatchMapping("/{questionId}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long questionId,
            @RequestParam QuestionStatus status
    ) {
        mentoringQuestionService.updateStatus(questionId, status);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<MentoringQuestionResponse> getQuestions() {
        return mentoringQuestionService.getQuestions();
    }

    @GetMapping("/{mentoringId}/mentees/{userId}/questions")
    public List<MentoringQuestionResponse> getQuestionsByMentee(
            @PathVariable Long mentoringId,
            @PathVariable Long userId) {
        return mentoringQuestionService.getQuestionsByMentee(mentoringId, userId);
    }

    @GetMapping("/{questionId}")
    public MentoringQuestionResponse getQuestion(@PathVariable Long questionId) {
        return mentoringQuestionService.getQuestion(questionId);
    }

    @PutMapping("/{questionId}")
    public MentoringQuestionResponse updateQuestion(
            @PathVariable Long questionId,
            @RequestBody @Valid UpdateQuestionRequest request
    ) {
        return mentoringQuestionService.updateQuestion(questionId, request);
    }

    @DeleteMapping("/{questionId}")
    public void deleteQuestion(@PathVariable Long questionId) {
        mentoringQuestionService.deleteQuestion(questionId);
    }
}
