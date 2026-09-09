package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.BusinessException;

public class PasswordAlreadyExistsException extends BusinessException {
    public PasswordAlreadyExistsException(String message) {
        super(message);
    }
}
