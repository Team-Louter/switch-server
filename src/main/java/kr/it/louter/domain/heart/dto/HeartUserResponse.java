package kr.it.louter.domain.heart.dto;

import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

@Getter
@Builder
public class HeartUserResponse {
    private Long userId;
    private String userName;
    private String profileImageUrl;

    public static HeartUserResponse from(User user) {
        return from(user, Function.identity());
    }

    public static HeartUserResponse from(User user, Function<String, String> fileUrlResolver) {
        return HeartUserResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .profileImageUrl(fileUrlResolver.apply(user.getProfileImageUrl()))
                .build();
    }
}
