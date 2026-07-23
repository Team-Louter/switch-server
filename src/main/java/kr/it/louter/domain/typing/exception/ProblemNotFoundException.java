package kr.it.louter.domain.typing.exception;

import kr.it.louter.global.exception.NotFoundException;

public class ProblemNotFoundException extends NotFoundException {
    public ProblemNotFoundException(String message) {
        super(message);
    }
}
