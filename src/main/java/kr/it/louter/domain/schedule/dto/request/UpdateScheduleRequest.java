package kr.it.louter.domain.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.schedule.entity.Color;
import kr.it.louter.domain.schedule.entity.ScheduleTarget;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class UpdateScheduleRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String content;

    @NotBlank
    private LocalDateTime startDate;

    @NotBlank
    private LocalDateTime endDate;

    @NotBlank
    private Color color;

    @NotNull
    private ScheduleTarget scheduleTarget;

    private List<Integer> generations;
    private List<Long> userIds;
}
