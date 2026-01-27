package kr.it.louter.domain.study.dto.response;

import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.repository.StudyRepository;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Builder
public class StudyResponse {
    private Long studyId;
    private String title;
    private String content;
    private String aiSummary;
    private LocalDateTime createdAt;

    public static StudyResponse from(Study study) {
        return StudyResponse.builder()
                .studyId(study.getStudyId())
                .title(study.getTitle())
                .content(study.getContent())
                .aiSummary(study.getAiSummary())
                .createdAt(study.getCreatedAt())
                .build();
    }
}
