package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.BusinessException;

public class MentoringQuestionAlreadyClosedException extends BusinessException {
    public MentoringQuestionAlreadyClosedException(String message) {
        super(message);
    }
}
