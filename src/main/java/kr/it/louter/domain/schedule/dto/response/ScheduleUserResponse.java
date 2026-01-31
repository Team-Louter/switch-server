package kr.it.louter.domain.schedule.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScheduleUserResponse {
    private long userId;
    private String userEmail;
    private String userName;
}
