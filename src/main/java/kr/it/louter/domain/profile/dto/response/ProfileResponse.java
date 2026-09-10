package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class ProfileResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private String recoveryEmail;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private String profileImageUrl;
    private List<Major> majors;
    private String githubUrl;
    private String linkedinUrl;
    private Role role;

    private Long postCount;
    private Long commentCount;
    private Long likedPostCount;
    private Long receivedLikeCount;
    private EquippedItemsResponse equippedItems;

    public static ProfileResponse from(User user, long postCount, long commentCount, long likedPostCount, long receivedLikeCount, ProfileUserEquipped equippedItems) {
        return from(user, postCount, commentCount, likedPostCount, receivedLikeCount, equippedItems, Function.identity());
    }

    public static ProfileResponse from(User user, long postCount, long commentCount, long likedPostCount,
                                       long receivedLikeCount, ProfileUserEquipped equippedItems , Function<String, String> fileUrlResolver) {
        return ProfileResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userEmail(user.getUserEmail())
                .recoveryEmail(user.getRecoveryEmail())
                .grade(user.getGrade())
                .classRoom(user.getClassRoom())
                .number(user.getNumber())
                .profileImageUrl(fileUrlResolver.apply(user.getProfileImageUrl()))
                .majors(user.getMajors())
                .githubUrl(user.getGithubUrl())
                .linkedinUrl(user.getLinkedinUrl())
                .role(user.getRole())
                .postCount(postCount)
                .commentCount(commentCount)
                .likedPostCount(likedPostCount)
                .receivedLikeCount(receivedLikeCount)
                .equippedItems(EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
