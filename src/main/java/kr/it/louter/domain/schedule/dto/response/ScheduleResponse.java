package kr.it.louter.domain.schedule.dto.response;

import kr.it.louter.domain.schedule.entity.Color;
import kr.it.louter.domain.schedule.entity.Schedule;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ScheduleResponse {
    private String title;
    private String content;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Color color;

    public static ScheduleResponse from(Schedule schedule) {
        return ScheduleResponse.builder()
                .title(schedule.getTitle())
                .content(schedule.getContent())
                .startDate(schedule.getStartDate())
                .endDate(schedule.getEndDate())
                .color(schedule.getColor())
                .build();
    }


}
