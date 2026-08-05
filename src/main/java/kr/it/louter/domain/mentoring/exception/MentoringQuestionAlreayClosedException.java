package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.BusinessException;

public class MentoringQuestionAlreayClosedException extends BusinessException {
    public MentoringQuestionAlreayClosedException(String message) {
        super(message);
    }
}
