package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.ServerLogicException;

public class MailSendException extends ServerLogicException {
    public MailSendException(String message) {
        super(message);
    }
}
