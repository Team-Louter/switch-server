package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class MentoringResponse {
    private Long mentoringId;
    private String mentoringName;
    private LocalDateTime createdAt;
    private List<MentoringMemberResponse> members;

    public static MentoringResponse from(Mentoring mentoring) {
        return from(mentoring, List.of());
    }

    public static MentoringResponse from(
            Mentoring mentoring,
            List<MentoringMember> members
    ) {
        return MentoringResponse.builder()
                .mentoringId(mentoring.getMentoringId())
                .mentoringName(mentoring.getMentoringName())
                .createdAt(mentoring.getCreatedAt())
                .members(members.stream()
                        .map(MentoringMemberResponse::from)
                        .toList())
                .build();
    }
}
