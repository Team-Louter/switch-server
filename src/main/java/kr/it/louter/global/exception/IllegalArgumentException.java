package kr.it.louter.global.exception;

public class IllegalArgumentException extends AuthenticationException {
    public IllegalArgumentException(String message) {
        super(message);
    }
}
