package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class ValidationException extends IllegalArgumentException {
  public ValidationException(String message) {
    super(message);
  }
}
