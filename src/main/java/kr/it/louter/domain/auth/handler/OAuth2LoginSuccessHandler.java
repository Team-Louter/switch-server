package kr.it.louter.domain.auth.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.OAuthCodeService;
import kr.it.louter.domain.auth.service.OAuthFrontendRedirectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final OAuthCodeService oauthCodeService;
    private final OAuthFrontendRedirectService redirectService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        CustomOAuth2User principal = (CustomOAuth2User) authentication.getPrincipal();
        User user = principal.getUser();
        String frontendRedirectUri = redirectService.consumeOrDefault(request);
        String targetUrl;

        try {
            String code = oauthCodeService.issue(user.getUserId());
            targetUrl = UriComponentsBuilder
                    .fromUriString(frontendRedirectUri)
                    .queryParam("code", code)
                    .build()
                    .encode()
                    .toUriString();
        } catch (RuntimeException exception) {
            log.error(
                    "OAuth exchange code issue failed: exceptionType={}",
                    exception.getClass().getSimpleName()
            );

            targetUrl = UriComponentsBuilder
                    .fromUriString(frontendRedirectUri)
                    .queryParam("error", "OAUTH_LOGIN_FAILED")
                    .build()
                    .encode()
                    .toUriString();
        }

        response.sendRedirect(targetUrl);
    }
}
