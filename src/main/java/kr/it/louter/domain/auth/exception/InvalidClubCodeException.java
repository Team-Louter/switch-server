package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class InvalidClubCodeException extends InvalidRequestException {
    public InvalidClubCodeException(String message) {
        super(message);
    }
}
