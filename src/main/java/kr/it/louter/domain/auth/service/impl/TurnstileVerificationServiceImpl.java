package kr.it.louter.domain.auth.service.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import kr.it.louter.domain.auth.exception.TurnstileVerificationException;
import kr.it.louter.domain.auth.service.TurnstileVerificationService;
import kr.it.louter.global.properties.TurnstileProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Slf4j
@Service
public class TurnstileVerificationServiceImpl implements TurnstileVerificationService {
    private static final String SITEVERIFY_URL =
            "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private static final int MAX_TOKEN_LENGTH = 2048;
    private static final int MIN_BYPASS_TOKEN_LENGTH = 64;

    private final RestClient restClient;
    private final TurnstileProperties properties;

    public TurnstileVerificationServiceImpl(
            @Qualifier("turnstileRestClient") RestClient restClient,
            TurnstileProperties properties
    ) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public void verify(String token, String expectedAction) {
        validateToken(token);

        if (isSwaggerBypassToken(token)) {
            log.warn(
                    "Turnstile Swagger bypass accepted: expectedAction={}",
                    expectedAction
            );
            return;
        }

        SiteverifyResponse response;

        try {
            response = restClient.post()
                    .uri(SITEVERIFY_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new SiteverifyRequest(
                            properties.getSecretKey(),
                            token
                    ))
                    .retrieve()
                    .body(SiteverifyResponse.class);
        } catch (RestClientException exception) {
            log.warn(
                    "Turnstile Siteverify request failed: exceptionType={}",
                    exception.getClass().getSimpleName()
            );

            throw new TurnstileVerificationException();
        }

        if (response == null) {
            log.warn("Turnstile verification failed: empty response");
            throw new TurnstileVerificationException();
        }

        boolean actionMatches =
                expectedAction.equals(response.action());

        boolean hostnameMatches =
                response.hostname() != null
                        && properties.getAllowedHostnames().stream()
                        .map(String::trim)
                        .anyMatch(hostname ->
                                hostname.equalsIgnoreCase(response.hostname())
                        );

        if (!response.success() || !actionMatches || !hostnameMatches) {
            log.warn(
                    "Turnstile verification rejected: success={}, " +
                            "returnedAction={}, expectedAction={}, actionMatches={}, " +
                            "returnedHostname={}, allowedHostnames={}, hostnameMatches={}, " +
                            "errorCodes={}",
                    response.success(),
                    response.action(),
                    expectedAction,
                    actionMatches,
                    response.hostname(),
                    properties.getAllowedHostnames(),
                    hostnameMatches,
                    safeErrorCodes(response.errorCodes())
            );

            throw new TurnstileVerificationException();
        }
    }

    private void validateToken(String token) {
        if (token == null || token.isBlank()) {
            log.warn("Turnstile verification rejected: missing token");
            throw new TurnstileVerificationException();
        }

        if (token.length() > MAX_TOKEN_LENGTH) {
            log.warn("Turnstile verification rejected: token too long");
            throw new TurnstileVerificationException();
        }
    }

    private boolean isSwaggerBypassToken(String token) {
        if (!properties.isSwaggerBypassEnabled()) {
            return false;
        }

        String configuredToken = properties.getSwaggerBypassToken();
        if (configuredToken == null
                || configuredToken.length() < MIN_BYPASS_TOKEN_LENGTH) {
            return false;
        }

        return MessageDigest.isEqual(
                configuredToken.getBytes(StandardCharsets.UTF_8),
                token.getBytes(StandardCharsets.UTF_8)
        );
    }

    private List<String> safeErrorCodes(List<String> errorCodes) {
        return errorCodes == null ? List.of() : errorCodes;
    }

    private record SiteverifyRequest(
            String secret,
            String response
    ) {
    }

    private record SiteverifyResponse(
            boolean success,
            String hostname,
            String action,
            @JsonProperty("error-codes")
            List<String> errorCodes
    ) {
    }
}
