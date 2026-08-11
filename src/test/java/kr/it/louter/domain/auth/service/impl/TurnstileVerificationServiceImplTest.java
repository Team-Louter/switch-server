package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.exception.TurnstileVerificationException;
import kr.it.louter.global.properties.TurnstileProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TurnstileVerificationServiceImplTest {

    private static final String SITEVERIFY_URL =
            "https://challenges.cloudflare.com/turnstile/v0/siteverify";
    private static final String SECRET_KEY = "test-secret-key";
    private static final String ALLOWED_HOSTNAME = "switch.louter.site";
    private static final String EXPECTED_ACTION = "login";
    private static final String VALID_TOKEN = "valid-turnstile-token";
    private static final String BYPASS_TOKEN = "b".repeat(64);

    private MockRestServiceServer mockServer;
    private TurnstileProperties properties;
    private TurnstileVerificationServiceImpl turnstileVerificationService;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();

        properties = new TurnstileProperties();
        properties.setSecretKey(SECRET_KEY);
        properties.setAllowedHostnames(Set.of(ALLOWED_HOSTNAME));

        turnstileVerificationService = new TurnstileVerificationServiceImpl(
                restClientBuilder.build(),
                properties
        );
    }

    @Test
    void verifySkipsCloudflareWhenSwaggerBypassTokenMatches() {
        properties.setSwaggerBypassEnabled(true);
        properties.setSwaggerBypassToken(BYPASS_TOKEN);

        assertThatCode(() -> turnstileVerificationService.verify(
                BYPASS_TOKEN,
                EXPECTED_ACTION
        )).doesNotThrowAnyException();

        mockServer.verify();
    }

    @Test
    void verifyCallsCloudflareWhenSwaggerBypassTokenDoesNotMatch() {
        properties.setSwaggerBypassEnabled(true);
        properties.setSwaggerBypassToken(BYPASS_TOKEN);

        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withSuccess("""
                        {
                          "success": false,
                          "error-codes": ["invalid-input-response"]
                        }
                        """, MediaType.APPLICATION_JSON));

        assertVerificationFails(() -> turnstileVerificationService.verify(
                "wrong-bypass-token",
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifySucceedsWhenCloudflareResponseIsValid() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "secret": "test-secret-key",
                          "response": "valid-turnstile-token"
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                          "success": true,
                          "hostname": "switch.louter.site",
                          "action": "login",
                          "error-codes": []
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThatCode(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        )).doesNotThrowAnyException();

        mockServer.verify();
    }

    @Test
    void verifyFailsWhenTokenIsExpiredOrDuplicated() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withSuccess("""
                        {
                          "success": false,
                          "error-codes": ["timeout-or-duplicate"]
                        }
                        """, MediaType.APPLICATION_JSON));

        assertVerificationFails(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifyFailsWhenActionDoesNotMatch() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withSuccess("""
                        {
                          "success": true,
                          "hostname": "switch.louter.site",
                          "action": "email_verification",
                          "error-codes": []
                        }
                        """, MediaType.APPLICATION_JSON));

        assertVerificationFails(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifyFailsWhenHostnameIsNotAllowed() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withSuccess("""
                        {
                          "success": true,
                          "hostname": "attacker.example.com",
                          "action": "login",
                          "error-codes": []
                        }
                        """, MediaType.APPLICATION_JSON));

        assertVerificationFails(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void verifyFailsWithoutCallingCloudflareWhenTokenIsBlank(String token) {
        assertVerificationFails(() -> turnstileVerificationService.verify(
                token,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifyFailsWithoutCallingCloudflareWhenTokenIsTooLong() {
        String oversizedToken = "a".repeat(2049);

        assertVerificationFails(() -> turnstileVerificationService.verify(
                oversizedToken,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifyFailsWhenCloudflareReturnsServerError() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withServerError());

        assertVerificationFails(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    @Test
    void verifyFailsWhenCloudflareRequestTimesOut() {
        mockServer.expect(requestTo(SITEVERIFY_URL))
                .andRespond(withException(
                        new SocketTimeoutException("simulated timeout")
                ));

        assertVerificationFails(() -> turnstileVerificationService.verify(
                VALID_TOKEN,
                EXPECTED_ACTION
        ));

        mockServer.verify();
    }

    private void assertVerificationFails(Runnable verification) {
        assertThatThrownBy(verification::run)
                .isInstanceOf(TurnstileVerificationException.class)
                .hasMessage("보안 인증에 실패했습니다. 다시 시도해주세요.");
    }
}
