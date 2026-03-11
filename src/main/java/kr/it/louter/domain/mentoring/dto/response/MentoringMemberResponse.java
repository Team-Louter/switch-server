package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MentoringMemberResponse {
    private Long memberId;
    private Long mentoringId;
    private Long userId;
    private Role role;

    public static MentoringMemberResponse from(MentoringMember member) {
        return MentoringMemberResponse.builder()
                .memberId(member.getMemberId())
                .mentoringId(member.getMentoring().getMentoringId())
                .userId(member.getUser().getUserId())
                .role(member.getRole())
                .build();
    }
}
