package kr.it.louter.global.exception;

public class NotFoundException extends AuthenticationException {
    public NotFoundException(String message) {
        super(message);
    }
}
