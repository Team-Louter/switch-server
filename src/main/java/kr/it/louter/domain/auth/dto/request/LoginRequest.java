package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.auth.entity.Provider;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @NotBlank
    private String userEmail;

    @NotBlank
    private String userPassword;

    @NotNull
    private Provider userProvider;

    private String turnstileToken;
}
