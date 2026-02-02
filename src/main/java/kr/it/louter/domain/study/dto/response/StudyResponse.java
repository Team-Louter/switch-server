package kr.it.louter.domain.study.dto.response;

import kr.it.louter.domain.study.entity.Study;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class StudyResponse {
    private Long studyId;
    private String authorName;
    private String title;
    private String content;
    private String summary;
    private LocalDateTime createdAt;

    public static StudyResponse from(Study study) {
        return StudyResponse.builder()
                .studyId(study.getStudyId())
                .authorName(study.getUser().getUserName())
                .title(study.getTitle())
                .content(study.getContent())
                .summary(study.getSummary())
                .createdAt(study.getCreatedAt())
                .build();
    }
}
