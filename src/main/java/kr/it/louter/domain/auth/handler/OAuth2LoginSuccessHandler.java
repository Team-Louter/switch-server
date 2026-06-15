package kr.it.louter.domain.auth.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.jwt.JwtTokenProvider;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisService redisService;
    private final UserRepository userRepository;
    private static final String FRONTEND_URL = "https://switch.louter.site";

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        CustomOAuth2User principal = (CustomOAuth2User) authentication.getPrincipal();
        User user = principal.getUser();

        userRepository.updateLastLoginAt(user.getUserId(), LocalDateTime.now());
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId(), user.getRole().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        String rtKey = "RefreshToken:" + user.getUserId();
        redisService.setRefreshToken(
                rtKey,
                refreshToken,
                jwtTokenProvider.getRefreshTokenExpiration()
        );

        ResponseCookie accessTokenCookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("None")
                .build();
        ResponseCookie refreshTokenCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .sameSite("None")
                .build();
        response.addHeader("Set-Cookie", accessTokenCookie.toString());
        response.addHeader("Set-Cookie", refreshTokenCookie.toString());

        if (!user.isRegistered()) {
            response.sendRedirect(FRONTEND_URL + "/extra-signup?token=" + accessToken);
        } else {
            response.sendRedirect(FRONTEND_URL + "/main?token=" + accessToken);
        }
    }
}
