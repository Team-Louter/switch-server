package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.Mentoring;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MentoringResponse {
    private Long mentoringId;
    private String mentoringName;
    private LocalDateTime createdAt;

    public static MentoringResponse from(Mentoring mentoring) {
        return MentoringResponse.builder()
                .mentoringId(mentoring.getMentoringId())
                .mentoringName(mentoring.getMentoringName())
                .createdAt(mentoring.getCreatedAt())
                .build();
    }
}
