package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class ItemTypeMismatchException extends InvalidRequestException {
    public ItemTypeMismatchException(String message) {
        super(message);
    }
}
