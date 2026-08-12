package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.exception.OAuthFlowException;
import kr.it.louter.domain.auth.service.OAuthCodeService;
import kr.it.louter.domain.auth.service.RedisService;
import kr.it.louter.global.properties.OAuthFrontendProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class OAuthCodeServiceImpl implements OAuthCodeService {

    private static final String CODE_PREFIX = "oauth:exchange:";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RedisService redisService;
    private final OAuthFrontendProperties properties;

    @Override
    public String issue(Long userId) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        redisService.setRefreshToken(
                buildKey(code),
                userId.toString(),
                properties.getExchangeCodeTtlMillis()
        );
        return code;
    }

    @Override
    public Long consume(String code) {
        String userId = redisService.getAndDelete(buildKey(code));
        if (userId == null) {
            throw invalidCodeException();
        }

        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException exception) {
            throw invalidCodeException();
        }
    }

    private String buildKey(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(code.getBytes(StandardCharsets.UTF_8));
            return CODE_PREFIX + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private OAuthFlowException invalidCodeException() {
        return new OAuthFlowException(
                "OAUTH_CODE_INVALID_OR_EXPIRED",
                "유효하지 않거나 만료된 인증 코드입니다."
        );
    }
}
