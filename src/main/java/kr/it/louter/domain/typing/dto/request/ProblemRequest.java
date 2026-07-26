package kr.it.louter.domain.typing.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.typing.entity.ProblemType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProblemRequest {
    @NotNull
    private ProblemType problemType;

    @NotBlank
    private String content;
}
