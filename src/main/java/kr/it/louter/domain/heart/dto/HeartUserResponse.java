package kr.it.louter.domain.heart.dto;

import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HeartUserResponse {
    private Long userId;
    private Integer studentId;
    private String userName;
    private String profileImageUrl;

    public static HeartUserResponse from(User user) {
        return HeartUserResponse.builder()
                .userId(user.getUserId())
                .studentId(user.getStudentId())
                .userName(user.getUserName())
                .profileImageUrl(user.getProfileImageUrl())
                .build();
    }
}
