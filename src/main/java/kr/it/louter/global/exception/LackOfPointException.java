package kr.it.louter.global.exception;

public class LackOfPointException extends InvalidRequestException {
    public LackOfPointException(String message) {
        super(message);
    }
}
