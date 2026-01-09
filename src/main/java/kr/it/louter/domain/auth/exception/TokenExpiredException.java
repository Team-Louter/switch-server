package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.AuthenticationException;

public class TokenExpiredException extends AuthenticationException {
    public TokenExpiredException(String message) {
        super(message);
    }
}
