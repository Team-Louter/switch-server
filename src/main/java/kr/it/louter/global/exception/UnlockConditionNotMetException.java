package kr.it.louter.global.exception;

public class UnlockConditionNotMetException extends InvalidRequestException {
    public UnlockConditionNotMetException(String message) {
        super(message);
    }
}
