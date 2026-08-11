package kr.it.louter.domain.auth.jwt;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private static final String SECRET =
            "qwertyuiopasdfghjklzxcvbnmqazwsxedcrfvtgbyhnujmikol";
    private static final long ACCESS_EXPIRATION = 60 * 60 * 1000L;
    private static final long REFRESH_EXPIRATION = 7 * 24 * 60 * 60 * 1000L;

    @Test
    void usesSeparateAccessAndRefreshTokenExpirations() {
        JwtTokenProvider provider = new JwtTokenProvider(
                SECRET,
                ACCESS_EXPIRATION,
                REFRESH_EXPIRATION
        );

        String accessToken = provider.generateAccessToken(1L, "STUDENT");
        String refreshToken = provider.generateRefreshToken(1L);

        assertThat(provider.getExpiration(accessToken))
                .isBetween(ACCESS_EXPIRATION - 1_000L, ACCESS_EXPIRATION);
        assertThat(provider.getExpiration(refreshToken))
                .isBetween(REFRESH_EXPIRATION - 1_000L, REFRESH_EXPIRATION);
        assertThat(provider.getAccessTokenExpiration())
                .isEqualTo(ACCESS_EXPIRATION);
        assertThat(provider.getRefreshTokenExpiration())
                .isEqualTo(REFRESH_EXPIRATION);
    }
}
