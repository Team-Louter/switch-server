package kr.it.louter.domain.typing.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TypingResultRequest {
    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal accuracy;

    @NotNull
    @Positive
    private Integer elapsedTime;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 4, fraction = 2)
    private BigDecimal averageSpeed;
}
