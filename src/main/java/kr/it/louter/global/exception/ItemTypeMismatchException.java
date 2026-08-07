package kr.it.louter.global.exception;

public class ItemTypeMismatchException extends InvalidRequestException {
    public ItemTypeMismatchException(String message) {
        super(message);
    }
}
