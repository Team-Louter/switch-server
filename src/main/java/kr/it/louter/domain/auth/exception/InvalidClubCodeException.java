package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class InvalidClubCodeException extends IllegalArgumentException {
    public InvalidClubCodeException(String message) {
        super(message);
    }
}
