package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
