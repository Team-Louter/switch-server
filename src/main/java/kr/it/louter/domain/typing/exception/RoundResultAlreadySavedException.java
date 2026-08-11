package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.BusinessException;

public class RoundResultAlreadySavedException extends BusinessException {
    public RoundResultAlreadySavedException(String message) {
        super(message);
    }
}
