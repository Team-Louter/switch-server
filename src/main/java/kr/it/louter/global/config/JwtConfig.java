package kr.it.louter.global.config;

import kr.it.louter.domain.auth.jwt.JwtAuthenticationFilter;
import kr.it.louter.domain.auth.jwt.JwtFilter;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.jwt.JwtUtil;
import kr.it.louter.domain.auth.service.RedisService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtConfig {
    private String secret;
    private Long accessExpiration;
    private Long refreshExpiration;

    @Bean
    @Primary
    public JwtTokenProvider jwtTokenProvider() {
        return new JwtTokenProvider(
                secret,
                accessExpiration,
                refreshExpiration
        );
    }

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil(secret, accessExpiration);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(secret, accessExpiration);
    }

    @Bean
    public JwtFilter jwtFilter(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtTokenProvider jwtTokenProvider,
            RedisService redisService
    ) {
        return new JwtFilter(jwtAuthenticationFilter, jwtTokenProvider, redisService);
    }
}
