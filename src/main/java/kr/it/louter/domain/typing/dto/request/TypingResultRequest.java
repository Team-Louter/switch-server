package kr.it.louter.domain.typing.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TypingResultRequest {
    private BigDecimal accuracy;
    private Integer elapsedTime;
    private BigDecimal averageSpeed;
}
