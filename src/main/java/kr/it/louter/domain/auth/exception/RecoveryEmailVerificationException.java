package kr.it.louter.domain.auth.exception;

public class RecoveryEmailVerificationException extends ValidationException {
    public RecoveryEmailVerificationException(String message) {
        super(message);
    }
}
