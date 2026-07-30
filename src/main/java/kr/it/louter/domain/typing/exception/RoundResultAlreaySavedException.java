package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.BusinessException;

public class RoundResultAlreaySavedException extends BusinessException {
    public RoundResultAlreaySavedException(String message) {
        super(message);
    }
}
