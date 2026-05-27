package kr.it.louter.domain.comment.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class InvalidCommentException extends InvalidRequestException {
    public InvalidCommentException(String message) {
        super(message);
    }
}
