package kr.it.louter.domain.notification.exception;

import kr.it.louter.global.exception.NotFoundException;

public class NotificationNotFoundException extends NotFoundException {
    public NotificationNotFoundException(String message) {
        super(message);
    }
}
