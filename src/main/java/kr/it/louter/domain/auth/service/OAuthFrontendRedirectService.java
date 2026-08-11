package kr.it.louter.domain.auth.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kr.it.louter.domain.auth.exception.OAuthFlowException;
import kr.it.louter.global.properties.OAuthFrontendProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OAuthFrontendRedirectService {

    private static final String SESSION_ATTRIBUTE =
            OAuthFrontendRedirectService.class.getName() + ".redirectUri";

    private final OAuthFrontendProperties properties;

    public void save(HttpServletRequest request, String redirectUri) {
        String allowedRedirectUri = findAllowedRedirectUri(redirectUri);
        if (allowedRedirectUri == null) {
            throw new OAuthFlowException(
                    "OAUTH_REDIRECT_URI_NOT_ALLOWED",
                    "허용되지 않은 OAuth 콜백 주소입니다."
            );
        }

        request.getSession(true).setAttribute(
                SESSION_ATTRIBUTE,
                allowedRedirectUri
        );
    }

    public String consumeOrDefault(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object storedRedirectUri = session.getAttribute(SESSION_ATTRIBUTE);
            session.removeAttribute(SESSION_ATTRIBUTE);

            if (storedRedirectUri instanceof String redirectUri) {
                String allowedRedirectUri = findAllowedRedirectUri(redirectUri);
                if (allowedRedirectUri != null) {
                    return allowedRedirectUri;
                }
            }
        }

        String defaultRedirectUri = findAllowedRedirectUri(
                properties.getDefaultRedirectUri()
        );
        if (defaultRedirectUri == null) {
            throw new IllegalStateException(
                    "OAuth default redirect URI must be included in allowed redirect URIs"
            );
        }
        return defaultRedirectUri;
    }

    private String findAllowedRedirectUri(String redirectUri) {
        if (redirectUri == null) {
            return null;
        }

        return properties.getAllowedRedirectUris().stream()
                .map(String::trim)
                .filter(redirectUri::equals)
                .findFirst()
                .orElse(null);
    }
}
