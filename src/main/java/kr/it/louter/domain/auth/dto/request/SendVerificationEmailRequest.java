package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendVerificationEmailRequest {
    @NotBlank
    private String userEmail;

    private String turnstileToken;
}
