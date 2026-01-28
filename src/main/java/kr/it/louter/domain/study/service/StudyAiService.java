package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.response.StudyResponse;

public interface StudyAiService {
    StudyResponse createAiSummary(Long StudyId);
}
