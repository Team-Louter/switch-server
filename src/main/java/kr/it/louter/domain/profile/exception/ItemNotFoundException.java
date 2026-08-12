package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.NotFoundException;

public class ItemNotFoundException extends NotFoundException {
    public ItemNotFoundException(String message) {
        super(message);
    }
}
