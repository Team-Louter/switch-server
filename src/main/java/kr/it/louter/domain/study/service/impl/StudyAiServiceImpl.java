package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.exception.StudyNotFoundException;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.AiSummaryService;
import kr.it.louter.domain.study.service.StudyAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudyAiServiceImpl implements StudyAiService {
    private final StudyRepository studyRepository;
    private final AiSummaryService aiSummaryService;

    @Override
    @Transactional
    public StudyResponse createAiSummary(Long studyId) {

        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다"));

        String summary = aiSummaryService.summarize(study.getContent());

        study.updateSummary(summary);

        return StudyResponse.from(study);
    }
}
