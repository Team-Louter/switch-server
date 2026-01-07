package kr.it.louter.domain.auth.dto.response;

import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {
    private String token;
    private Integer hakbun;
    private String userName;
    private Long userId;
    private String userEmail;
    private Provider userProvider;

    public static LoginResponse from(User user, String jwtToken) {
        return LoginResponse.builder()
                .token(jwtToken)
                .hakbun(user.getHakbun())
                .userName(user.getUserName())
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userProvider(user.getUserProvider())
                .build();
    }
}
