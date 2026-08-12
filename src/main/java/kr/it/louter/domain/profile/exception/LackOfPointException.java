package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class LackOfPointException extends InvalidRequestException {
    public LackOfPointException(String message) {
        super(message);
    }
}
