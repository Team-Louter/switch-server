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

    @GetMapping("/me")
    public List<StudyResponse> getMyStudies() {
        return studyService.getMyStudies();
    }

    @GetMapping("/me/statuses")
    public List<StudySubmissionResponse> getMySubmissionStatuses(
            @RequestParam Integer year,
            @RequestParam Integer month)
    {
        return studyService.getMySubmissionStatuses(year, month);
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
