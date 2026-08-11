package kr.it.louter.global.exception.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.it.louter.domain.auth.service.OAuthFrontendRedirectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final OAuthFrontendRedirectService redirectService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String errorCode = resolveErrorCode(exception);
        String frontendRedirectUri = redirectService.consumeOrDefault(request);

        log.warn("Google OAuth failed: errorCode={}", errorCode);

        String targetUrl = UriComponentsBuilder
                .fromUriString(frontendRedirectUri)
                .queryParam("error", errorCode)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String resolveErrorCode(AuthenticationException exception) {
        if (exception instanceof OAuth2AuthenticationException oauthException) {
            String providerErrorCode = oauthException.getError().getErrorCode();
            if ("email_already_exists".equals(providerErrorCode)) {
                return "OAUTH_EMAIL_ALREADY_EXISTS";
            }
            if ("access_denied".equals(providerErrorCode)) {
                return "OAUTH_ACCESS_DENIED";
            }
        }

        return "OAUTH_LOGIN_FAILED";
    }
}
