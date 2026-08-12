package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.NotFoundException;

public class ProfileUserEquippedNotFoundException extends NotFoundException {
    public ProfileUserEquippedNotFoundException(String message) {
        super(message);
    }
}