package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ClubReportRequest {
    @NotNull
    @NotEmpty
    private List<Long> scheduleIds;

    @NotNull
    private Integer year;

    @NotNull
    private Integer month;

    @NotNull
    private Integer weekNumber;
}
