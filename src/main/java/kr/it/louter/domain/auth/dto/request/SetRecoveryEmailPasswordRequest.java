package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SetRecoveryEmailPasswordRequest {
    @NotBlank
    private String newPassword;

    @NotBlank
    private String confirmPassword;
}
