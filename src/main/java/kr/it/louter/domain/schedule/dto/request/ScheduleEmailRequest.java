package kr.it.louter.domain.schedule.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ScheduleEmailRequest {
    private String userEmail;
    private String userName;
    private String scheduleTitle;
    private String scheduleContent;
    private LocalDateTime scheduleDate;
}
