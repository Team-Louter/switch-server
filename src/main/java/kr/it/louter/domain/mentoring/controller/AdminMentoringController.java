package kr.it.louter.domain.mentoring.controller;

import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorDetailResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringMentorsResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringOverviewResponse;
import kr.it.louter.domain.mentoring.dto.response.AdminMentoringQuestionDetailResponse;
import kr.it.louter.domain.mentoring.entity.MentorState;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import kr.it.louter.domain.mentoring.service.AdminMentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/mentoring")
public class AdminMentoringController {
    private final AdminMentoringService adminMentoringService;

    @GetMapping("/overview")
    public AdminMentoringOverviewResponse getOverview() {
        return adminMentoringService.getOverview();
    }

    @GetMapping("/mentors")
    public List<AdminMentoringMentorsResponse> getMentors(
            @RequestParam(required = false) String mentorName,
            @RequestParam(required = false) MentorState state
    ) {
        return adminMentoringService.getMentors(mentorName, state);
    }

    @GetMapping("/mentors/{mentorId}")
    public AdminMentoringMentorDetailResponse getMentorDetail(
            @PathVariable Long mentorId,
            @RequestParam(required = false) String questionTitle,
            @RequestParam(required = false) QuestionStatus status
    ) {
        return adminMentoringService.getMentorDetail(mentorId, questionTitle, status);
    }

    @GetMapping("/questions/{questionId}")
    public AdminMentoringQuestionDetailResponse getQuestionDetail(@PathVariable Long questionId) {
        return adminMentoringService.getQuestionDetail(questionId);
    }

}
