package kr.it.louter.domain.study.controller;

import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.service.StudyAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/studies")
public class StudyAiController {
    private final StudyAiService studyAiService;

    @PostMapping("/{studyId}/summary")
    public StudyResponse createAiSummary(Long StudyId) {
        return studyAiService.createAiSummary(StudyId);
    }
}
