package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class ValidationException extends InvalidRequestException {
  public ValidationException(String message) {
    super(message);
  }
}
