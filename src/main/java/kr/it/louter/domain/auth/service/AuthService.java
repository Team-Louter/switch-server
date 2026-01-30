package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.GoogleExtraRequest;
import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.entity.User;

public interface AuthService {
    void signup(SignupRequest signupRequest);

    String login(LoginRequest loginRequest);

    User getUser(String userEmail);

    void extraSignup(Long userId, GoogleExtraRequest request);

    User getCurrentUser();

    int determineGenerationByHakbun(Integer hakbun);
}
