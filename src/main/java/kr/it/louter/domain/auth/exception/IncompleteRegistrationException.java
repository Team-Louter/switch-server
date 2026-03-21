package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.BusinessException;

public class IncompleteRegistrationException extends BusinessException {
    public IncompleteRegistrationException(String message) {
        super(message);
    }
}
