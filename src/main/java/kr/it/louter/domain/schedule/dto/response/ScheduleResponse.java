package kr.it.louter.domain.schedule.dto.response;

import kr.it.louter.domain.schedule.entity.Color;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ScheduleResponse {
    private Long scheduleId;
    private String title;
    private String content;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Color color;
    private List<ScheduleUserResponse> users;

    public static ScheduleResponse from(Schedule schedule) {
        return ScheduleResponse.builder()
                .scheduleId(schedule.getScheduleId())
                .title(schedule.getTitle())
                .content(schedule.getContent())
                .startDate(schedule.getStartDate())
                .endDate(schedule.getEndDate())
                .color(schedule.getColor())
                .users(
                        schedule.getScheduleUsers().stream()
                                .map(scheduleUser -> ScheduleUserResponse.builder()
                                        .userId(scheduleUser.getUser().getUserId())
                                        .userEmail(scheduleUser.getUser().getUserEmail())
                                        .userName(scheduleUser.getUser().getUserName())
                                        .build())
                                .toList()
                )
                .build();
    }
}
