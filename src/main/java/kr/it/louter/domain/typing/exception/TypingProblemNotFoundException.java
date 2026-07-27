package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.NotFoundException;

public class TypingProblemNotFoundException extends NotFoundException {
    public TypingProblemNotFoundException(String message) {
        super(message);
    }
}
