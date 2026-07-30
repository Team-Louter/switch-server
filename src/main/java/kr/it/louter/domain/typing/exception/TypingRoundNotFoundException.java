package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.NotFoundException;

public class TypingRoundNotFoundException extends NotFoundException {
    public TypingRoundNotFoundException(String message) {
        super(message);
    }
}
