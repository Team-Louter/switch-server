package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.NotFoundException;

public class MentoringMessageNotFoundException extends NotFoundException {
    public MentoringMessageNotFoundException(String message) {
        super(message);
    }
}
