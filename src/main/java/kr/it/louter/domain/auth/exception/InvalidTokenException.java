package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.AuthenticationException;

public class InvalidTokenException extends AuthenticationException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
