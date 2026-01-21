package kr.it.louter.domain.comment.exception;

import kr.it.louter.global.exception.NotFoundException;

public class CommentNotFoundException extends NotFoundException {
    public CommentNotFoundException(String message) {
        super(message);
    }
}
