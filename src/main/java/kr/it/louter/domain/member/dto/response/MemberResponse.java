package kr.it.louter.domain.member.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class MemberResponse {
    private Long userId;
    private String userName;
    private String profileImageUrl;
    private List<Major> majors;
    private Role role;
    private Integer generation;
    private String githubUrl;
    private String linkedinUrl;
    private Integer studentId;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private String userEmail;
    private EquippedItemsResponse equippedItems;

    public static MemberResponse from(User user) {
        return from(user, Function.identity());
    }

    public static MemberResponse from(User user, Function<String, String> fileUrlResolver) {
        return from(user, null, fileUrlResolver);
    }

    public static MemberResponse from(User user, ProfileUserEquipped equippedItems, Function<String, String> fileUrlResolver) {
        return MemberResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .profileImageUrl(fileUrlResolver.apply(user.getProfileImageUrl()))
                .majors(user.getMajors())
                .role(user.getRole())
                .generation(user.getGeneration())
                .githubUrl(user.getGithubUrl())
                .linkedinUrl(user.getLinkedinUrl())
                .studentId(user.getStudentId())
                .grade(user.getGrade())
                .classRoom(user.getClassRoom())
                .number(user.getNumber())
                .equippedItems(equippedItems == null
                        ? null
                        : EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
