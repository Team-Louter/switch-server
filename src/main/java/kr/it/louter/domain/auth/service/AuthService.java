package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.GoogleExtraRequest;
import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.ResetPasswordRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.dto.OAuthLoginResult;
import kr.it.louter.domain.auth.entity.User;

import java.util.Map;

public interface AuthService {
    void signup(SignupRequest signupRequest);

    Map<String, String> login(LoginRequest loginRequest);

    OAuthLoginResult exchangeGoogleOAuthCode(String code);

    void logout(String accessToken);

    String refreshAccessToken(String refreshToken);

    User getUser(String userEmail);

    void extraSignup(Long userId, GoogleExtraRequest request);

    User getCurrentUser();

    int determineGenerationByStudentId(Integer studentId);

    String findEmail(String userName, Integer studentId);

    boolean existsByEmail(String userEmail);

    void findPassword(String userEmail);

    void resetPassword(ResetPasswordRequest request);
}
