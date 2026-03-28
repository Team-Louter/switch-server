package kr.it.louter.domain.nickname.exception;

import kr.it.louter.global.exception.BusinessException;

public class InsufficientNicknameException extends BusinessException {
    public InsufficientNicknameException(String message) {
        super(message);
    }
}
