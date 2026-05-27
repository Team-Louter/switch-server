package kr.it.louter.domain.post.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class InvalidPostTagException extends InvalidRequestException {
    public InvalidPostTagException(String message) {
        super(message);
    }
}
