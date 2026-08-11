package kr.it.louter.domain.auth.dto;

import kr.it.louter.domain.auth.entity.User;

public record OAuthLoginResult(
        User user,
        String accessToken,
        String refreshToken
) {
}
