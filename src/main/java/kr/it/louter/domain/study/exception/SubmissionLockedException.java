package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.BusinessException;

public class SubmissionLockedException extends BusinessException {
    public SubmissionLockedException(String message) {
        super(message);
    }
}
