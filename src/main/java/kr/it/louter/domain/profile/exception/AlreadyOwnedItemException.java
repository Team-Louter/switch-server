package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.AlreadyUsingException;

public class AlreadyOwnedItemException extends AlreadyUsingException {
    public AlreadyOwnedItemException(String message) {
        super(message);
    }
}
