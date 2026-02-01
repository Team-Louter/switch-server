package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProfileResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private String profileImageUrl;
    private List<Major> majors;

    private Long postCount;
    private Long commentCount;
    private Long likedPostCount;
    private Long receivedLikeCount;

    public static ProfileResponse from(User user, long postCount, long commentCount, long likePostCount, long receivedLikeCount ) {
        return ProfileResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userEmail(user.getUserEmail())
                .grade(user.getGrade())
                .classRoom(user.getClassRoom())
                .number(user.getNumber())
                .profileImageUrl(user.getProfileImageUrl())
                .majors(user.getMajors())
                .postCount(postCount)
                .commentCount(commentCount)
                .likedPostCount(likePostCount)
                .receivedLikeCount(receivedLikeCount)
                .build();
    }
}
