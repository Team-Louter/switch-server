package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.NoAuthorityException;

public class SubmissionLockedException extends NoAuthorityException {
    public SubmissionLockedException(String message) {
        super(message);
    }
}
