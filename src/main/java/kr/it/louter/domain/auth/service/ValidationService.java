package kr.it.louter.domain.auth.service;

import kr.it.louter.domain.auth.dto.request.LoginRequest;
import kr.it.louter.domain.auth.dto.request.SignupRequest;
import kr.it.louter.domain.auth.entity.Provider;

public interface ValidationService {
    void checkNull(SignupRequest signupRequest);

    void checkNull(LoginRequest loginRequest);

    void checkPassword(String password, String confirmPassword);

    void checkEmail(String email);

    void checkExistAccount(String userEmail, Provider provider);
}
