package kr.it.louter.domain.file.exception;

import kr.it.louter.global.exception.InvalidRequestException;

public class InvalidFileException extends InvalidRequestException {
  public InvalidFileException(String message) {
    super(message);
  }
}
