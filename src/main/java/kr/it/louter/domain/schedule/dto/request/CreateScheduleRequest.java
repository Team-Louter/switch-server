package kr.it.louter.domain.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import kr.it.louter.domain.schedule.entity.Color;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CreateScheduleRequest {
    @NotBlank
    private String title;

    private String content;

    @NotBlank
    private LocalDateTime startDate;

    @NotBlank
    private LocalDateTime endDate;

    @NotBlank
    private Color color;

    private List<Integer> generations;
    private List<Long> userIds;
}
