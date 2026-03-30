package kr.it.louter.domain.study.service;


import kr.it.louter.domain.study.dto.response.AiSummaryResponse;

public interface AiSummaryService {
    AiSummaryResponse summarizeStudyLog(String fullContent);
    String generateClubActivity(String combinedContent);
}
