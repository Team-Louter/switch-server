package kr.it.louter.domain.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GoogleExtraRequest {
    @NotBlank
    private String userName;

    @NotNull
    private Integer studentId;

    @NotBlank
    private String clubCode;
}
