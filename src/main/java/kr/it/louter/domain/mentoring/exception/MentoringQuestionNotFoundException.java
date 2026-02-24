package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.NotFoundException;

public class MentoringQuestionNotFoundException extends NotFoundException {
    public MentoringQuestionNotFoundException(String message) {
        super(message);
    }
}
