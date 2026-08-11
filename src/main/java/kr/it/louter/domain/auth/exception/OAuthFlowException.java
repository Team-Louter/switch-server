package kr.it.louter.domain.auth.exception;

import kr.it.louter.global.exception.BusinessException;
import lombok.Getter;

@Getter
public class OAuthFlowException extends BusinessException {

    private final String code;

    public OAuthFlowException(String code, String message) {
        super(message);
        this.code = code;
    }
}
