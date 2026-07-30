package kr.it.louter.domain.typing.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TypingResultRequest {
    @NotNull
    private BigDecimal accuracy;

    @NotNull
    private Integer elapsedTime;

    @NotNull
    private BigDecimal averageSpeed;
}
