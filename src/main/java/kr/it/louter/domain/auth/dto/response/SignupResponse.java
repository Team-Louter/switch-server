package kr.it.louter.domain.auth.dto.response;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.entity.Provider;
import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
public class SignupResponse {
    private Long userId;
    private String userEmail;
    private Provider userProvider;

    public static SignupResponse from(User user) {
        return SignupResponse.builder()
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userProvider(user.getUserProvider())
                .build();
    }
}
