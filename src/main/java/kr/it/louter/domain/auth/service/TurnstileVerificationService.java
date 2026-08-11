package kr.it.louter.domain.auth.service;

public interface TurnstileVerificationService {
    void verify(String token, String expectedAction);
}
