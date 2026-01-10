package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.AlreadyUsingException;

public class AlreadyUsingEmailException extends AlreadyUsingException {
    public AlreadyUsingEmailException(String message) {
        super(message);
    }
}
