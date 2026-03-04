package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.entity.Status;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @RequestPart("request") CreateQuestionRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
    ) {
        return mentoringQuestionService.createQuestion(request, files);
    }

    @PatchMapping("/{questionId}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long questionId,
            @RequestParam Status status
    ) {
        mentoringQuestionService.updateStatus(questionId, status);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<QuestionResponse> getQuestions() {
        return mentoringQuestionService.getQuestions();
    }

    @GetMapping("/{mentoringId}/mentees/{userId}/questions")
    public List<QuestionResponse> getQuestionsByMentee(
            @PathVariable Long mentoringId,
            @PathVariable Long userId) {
        return mentoringQuestionService.getQuestionsByMentee(mentoringId, userId);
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
