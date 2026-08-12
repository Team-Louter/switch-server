package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class UnlockConditionNotMetException extends InvalidRequestException {
    public UnlockConditionNotMetException(String message) {
        super(message);
    }
}
