package kr.it.louter.domain.mentoring.exception;

import kr.it.louter.global.exception.NoAuthorityException;

public class NotMentoringMemberException extends NoAuthorityException {
    public NotMentoringMemberException(String message) {
        super(message);
    }
}
