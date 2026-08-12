package kr.it.louter.domain.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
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

        assertThat(getTokenLifetime(provider, accessToken))
                .isEqualTo(ACCESS_EXPIRATION);
        assertThat(getTokenLifetime(provider, refreshToken))
                .isEqualTo(REFRESH_EXPIRATION);
        assertThat(provider.getExpiration(accessToken))
                .isPositive()
                .isLessThanOrEqualTo(ACCESS_EXPIRATION);
        assertThat(provider.getExpiration(refreshToken))
                .isPositive()
                .isLessThanOrEqualTo(REFRESH_EXPIRATION);
        assertThat(provider.getAccessTokenExpiration())
                .isEqualTo(ACCESS_EXPIRATION);
        assertThat(provider.getRefreshTokenExpiration())
                .isEqualTo(REFRESH_EXPIRATION);
    }

    private long getTokenLifetime(JwtTokenProvider provider, String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(provider.key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
    }
}
