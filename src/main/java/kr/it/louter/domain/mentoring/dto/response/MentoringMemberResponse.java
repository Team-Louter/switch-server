package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

@Getter
@Builder
public class MentoringMemberResponse {
    private Long memberId;
    private Long mentoringId;
    private Long userId;
    private String userName;
    private String profileImageUrl;
    private Role role;

    public static MentoringMemberResponse from(
            MentoringMember member,
            Function<String, String> fileUrlResolver
    ) {
        return MentoringMemberResponse.builder()
                .memberId(member.getMemberId())
                .mentoringId(member.getMentoring().getMentoringId())
                .userId(member.getUser().getUserId())
                .userName(member.getUser().getUserName())
                .profileImageUrl(fileUrlResolver.apply(member.getUser().getProfileImageUrl()))
                .role(member.getRole())
                .build();
    }

    public static MentoringMemberResponse from(MentoringMember member) {
        return from(member, Function.identity());
    }
}
