package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendRecoveryEmailVerificationRequest {
    @NotBlank
    @Email
    @Size(max = 254)
    private String recoveryEmail;

    @NotBlank
    private String turnstileToken;
}
