package kr.it.louter.domain.file.exception;

import kr.it.louter.global.exception.IllegalArgumentException;

public class InvalidFileException extends IllegalArgumentException {
  public InvalidFileException(String message) {
    super(message);
  }
}
