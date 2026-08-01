package kr.it.louter.domain.study.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.study.dto.request.StudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.dto.response.StudySubmissionResponse;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/studies")
public class StudyController {
    private final StudyService studyService;

    @PostMapping
    public StudyResponse createStudy(@RequestBody @Valid StudyRequest request) {
        return studyService.createStudy(request);
    }

    @GetMapping
    public List<StudyResponse> getStudies() {
        return studyService.getStudies();
    }

    @GetMapping("/me/studies")
    public List<StudyResponse> getMyStudies() {
        return studyService.getMyStudies();
    }

    @GetMapping("/submission-statuses")
    public List<StudySubmissionResponse> getSubmissionStatuses(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam Integer weekNumber
    ) {
        return studyService.getSubmissionStatuses(year, month, weekNumber);
    }

    @GetMapping("/me/submission-status")
    public StudySubmissionResponse getMySubmissionStatus(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam Integer weekNumber)
    {
        return studyService.getMySubmissionStatus(year, month, weekNumber);
    }

    @GetMapping("/me/study")
    public StudyResponse getMyStudy(
            @RequestParam Integer year,
            @RequestParam Integer month,
            @RequestParam Integer weekNumber)
    {
        return studyService.getMyStudy(year, month, weekNumber);
    }

    @GetMapping("/{studyId}")
    public StudyResponse getStudy(@PathVariable Long studyId) {
        return studyService.getStudy(studyId);
    }

    @PutMapping("/{studyId}")
    public StudyResponse updateStudy(
            @PathVariable Long studyId,
            @RequestBody @Valid StudyRequest request) {
        return studyService.updateStudy(studyId, request);
    }

    @DeleteMapping("/{studyId}")
    public void deleteStudy(@PathVariable Long studyId) {
        studyService.deleteStudy(studyId);
    }
}
