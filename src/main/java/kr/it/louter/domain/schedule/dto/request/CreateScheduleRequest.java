package kr.it.louter.domain.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateScheduleRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String content;
}
