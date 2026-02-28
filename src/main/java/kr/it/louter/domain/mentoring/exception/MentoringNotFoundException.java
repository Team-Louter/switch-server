package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.NotFoundException;

public class MentoringNotFoundException extends NotFoundException {
    public MentoringNotFoundException(String message) {
        super(message);
    }
}
