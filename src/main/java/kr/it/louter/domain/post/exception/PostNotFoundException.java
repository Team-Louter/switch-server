package kr.it.louter.domain.post.exception;

import kr.it.louter.global.exception.NotFoundException;

public class PostNotFoundException extends NotFoundException {
  public PostNotFoundException(String message) {
    super(message);
  }
}
