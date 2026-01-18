package kr.it.louter.domain.post.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class InvalidPostTagException extends IllegalArgumentException {
    public InvalidPostTagException(String message) {
        super(message);
    }
}
