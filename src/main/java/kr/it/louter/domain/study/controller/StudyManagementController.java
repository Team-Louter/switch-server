package kr.it.louter.domain.study.controller;

import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.dto.response.StudySubmissionResponse;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/management/studies")
public class StudyManagementController {
    private final StudyService studyService;

    @GetMapping
    public List<StudyResponse> getStudies() {
        return studyService.getStudies();
    }

    @GetMapping("/statuses")
    public List<StudySubmissionResponse> getSubmissionStatuses(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam Integer weekNumber
    ) {
        return studyService.getSubmissionStatuses(year, month, weekNumber);
    }
}
