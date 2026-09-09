package kr.it.louter.domain.auth.exception;

public class SchoolEmailCannotBeRecoveryEmailException extends ValidationException {
    public SchoolEmailCannotBeRecoveryEmailException(String message) {
        super(message);
    }
}
