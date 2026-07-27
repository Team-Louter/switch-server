package kr.it.louter.domain.typing.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TypingProblemRequest {
    @NotNull
    private TypingProblemType problemType;

    @NotBlank
    private String content;
}
