package kr.it.louter.global.exception;

public class AlreadyUsingException extends AuthenticationException {
    public AlreadyUsingException(String message) {
        super(message);
    }
}
