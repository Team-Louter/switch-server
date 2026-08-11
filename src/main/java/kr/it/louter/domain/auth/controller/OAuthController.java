package kr.it.louter.domain.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kr.it.louter.domain.auth.dto.OAuthLoginResult;
import kr.it.louter.domain.auth.dto.request.OAuthCodeExchangeRequest;
import kr.it.louter.domain.auth.dto.response.LoginResponse;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.auth.service.OAuthFrontendRedirectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/oauth/google")
public class OAuthController {

    private final OAuthFrontendRedirectService redirectService;
    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/start")
    public ResponseEntity<Void> start(
            @RequestParam("redirect_uri") String redirectUri,
            HttpServletRequest request
    ) {
        redirectService.save(request, redirectUri);
        return ResponseEntity.status(302)
                .location(URI.create("/oauth2/authorization/google"))
                .build();
    }

    @PostMapping("/exchange")
    public ResponseEntity<LoginResponse> exchange(
            @RequestBody @Valid OAuthCodeExchangeRequest request,
            HttpServletResponse response
    ) {
        OAuthLoginResult result = authService.exchangeGoogleOAuthCode(
                request.getCode()
        );

        addAuthCookies(
                response,
                result.accessToken(),
                result.refreshToken()
        );

        return ResponseEntity.ok(LoginResponse.from(
                result.user(),
                result.accessToken()
        ));
    }

    private void addAuthCookies(
            HttpServletResponse response,
            String accessToken,
            String refreshToken
    ) {
        ResponseCookie accessTokenCookie = ResponseCookie
                .from("access_token", accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofMillis(
                        jwtTokenProvider.getAccessTokenExpiration()
                ))
                .sameSite("None")
                .build();

        ResponseCookie refreshTokenCookie = ResponseCookie
                .from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.ofMillis(
                        jwtTokenProvider.getRefreshTokenExpiration()
                ))
                .sameSite("None")
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                accessTokenCookie.toString()
        );
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshTokenCookie.toString()
        );
    }
}
