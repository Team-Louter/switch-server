package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.NoAuthorityException;

public class ForbiddenAccessException extends NoAuthorityException {
    public ForbiddenAccessException(String message) {
        super(message);
    }
}
