package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OAuthCodeExchangeRequest {

    @NotBlank
    @Size(max = 256)
    private String code;
}
