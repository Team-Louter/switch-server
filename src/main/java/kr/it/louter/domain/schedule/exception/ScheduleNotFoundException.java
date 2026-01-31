package kr.it.louter.domain.schedule.exception;

import kr.it.louter.global.exception.NotFoundException;

public class ScheduleNotFoundException extends NotFoundException {
    public ScheduleNotFoundException(String message) {
        super(message);
    }
}
