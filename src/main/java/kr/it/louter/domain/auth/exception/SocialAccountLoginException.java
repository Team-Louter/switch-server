package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.AuthenticationException;

public class SocialAccountLoginException extends AuthenticationException {
    public SocialAccountLoginException(String message) {
        super(message);
    }
}
