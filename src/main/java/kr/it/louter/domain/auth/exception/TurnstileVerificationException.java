package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.BusinessException;

public class TurnstileVerificationException extends BusinessException {
  public TurnstileVerificationException() {
    super("보안 인증에 실패했습니다. 다시 시도해주세요.");
  }
}
