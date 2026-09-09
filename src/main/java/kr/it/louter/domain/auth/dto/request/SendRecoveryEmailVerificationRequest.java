package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendRecoveryEmailVerificationRequest {
    @NotBlank
    @Email
    private String recoveryEmail;

    @NotBlank
    private String turnstileToken;
}
