package kr.it.louter.global.exception;

public class AlreadyOwnedItemException extends AlreadyUsingException {
    public AlreadyOwnedItemException(String message) {
        super(message);
    }
}
