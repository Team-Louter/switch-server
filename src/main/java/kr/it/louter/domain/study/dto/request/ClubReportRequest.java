package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClubReportRequest {
    @NotNull
    private Long scheduleId;

    @NotNull
    private Integer month;

    @NotNull
    private Integer weekNumber;
}
