package kr.it.louter.domain.comment.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class CommentNotInPostException extends InvalidRequestException {
    public CommentNotInPostException(String message) {
        super(message);
    }
}
