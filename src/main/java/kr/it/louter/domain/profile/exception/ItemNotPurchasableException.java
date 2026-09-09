package kr.it.louter.domain.profile.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class ItemNotPurchasableException extends InvalidRequestException {
    public ItemNotPurchasableException(String message) {
        super(message);
    }
}
