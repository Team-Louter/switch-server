package kr.it.louter.domain.comment.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class CommentNotInPostException extends IllegalArgumentException {
    public CommentNotInPostException(String message) {
        super(message);
    }
}
