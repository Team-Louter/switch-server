package kr.it.louter.domain.study.exception;

import kr.it.louter.global.exception.NotFoundException;

public class ClubReportNotFoundException extends NotFoundException {
    public ClubReportNotFoundException(String message) {
        super(message);
    }
}
