package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.NotFoundException;

public class StudyNotFoundException extends NotFoundException {
    public StudyNotFoundException(String message) {
        super(message);
    }
}
