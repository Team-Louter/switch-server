package kr.it.louter.domain.comment.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class InvalidCommentException extends IllegalArgumentException {
    public InvalidCommentException(String message) {
        super(message);
    }
}
