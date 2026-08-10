package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.NoAuthorityException;

public class ForbiddenAccessException extends NoAuthorityException {
    public ForbiddenAccessException(String message) {
        super(message);
    }
}
