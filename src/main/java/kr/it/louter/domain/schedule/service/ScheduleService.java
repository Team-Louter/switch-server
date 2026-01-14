package kr.it.louter.domain.schedule.service;

import kr.it.louter.domain.schedule.dto.request.CreateScheduleRequest;
import kr.it.louter.domain.schedule.dto.request.UpdateScheduleRequest;
import kr.it.louter.domain.schedule.dto.response.ScheduleResponse;
import java.util.List;

public interface ScheduleService {
    void createSchedule(CreateScheduleRequest request);

    List<ScheduleResponse> getSchedules();

    ScheduleResponse getSchedule(Long scheduleId);

    void updateSchedule(Long scheduleId, UpdateScheduleRequest request);

    void deleteSchedule(Long scheduleId);
}
