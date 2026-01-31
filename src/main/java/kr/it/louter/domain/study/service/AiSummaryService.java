package kr.it.louter.domain.study.service;


import kr.it.louter.domain.study.dto.response.AiSummaryResponse;

public interface AiSummaryService {
    AiSummaryResponse summarize(String content);

}
