package kr.it.louter.domain.study.controller;

import kr.it.louter.domain.study.dto.request.CreateStudyRequest;
import kr.it.louter.domain.study.dto.request.UpdateStudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/studies")
public class StudyController {
    private final StudyService studyService;

    @PostMapping
    public StudyResponse createStudy(@RequestBody CreateStudyRequest request) {
        return studyService.createStudy(request);
    }

    @GetMapping
    public List<StudyResponse> getStudies() {
        return studyService.getStudies();
    }

    @GetMapping("/me")
    public List<StudyResponse> getMyStudies() {
        return studyService.getMyStudies();
    }
    @GetMapping("/{studyId}")
    public StudyResponse getStudy(@PathVariable Long studyId) {
        return studyService.getStudy(studyId);
    }

    @PutMapping("/{studyId}")
    public StudyResponse updateStudy(
            @PathVariable Long studyId,
            @RequestBody UpdateStudyRequest request) {
        return studyService.updateStudy(studyId, request);
    }

    @DeleteMapping("/{studyId}")
    public void deleteStudy(@PathVariable Long studyId) {
        studyService.deleteStudy(studyId);
    }

}
