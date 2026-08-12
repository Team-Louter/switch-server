package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.BusinessException;

public class ItemNotOwnedException extends BusinessException {
    public ItemNotOwnedException(String message) {
        super(message);
    }
}
