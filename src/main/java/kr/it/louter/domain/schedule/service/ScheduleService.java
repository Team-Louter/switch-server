package kr.it.louter.domain.schedule.service;

import kr.it.louter.domain.schedule.dto.request.CreateScheduleRequest;
import kr.it.louter.domain.schedule.dto.request.UpdateScheduleRequest;
import kr.it.louter.domain.schedule.dto.response.ScheduleResponse;

import java.util.List;

public interface ScheduleService {
    ScheduleResponse createSchedule(CreateScheduleRequest request);

    List<ScheduleResponse> getSchedules();

    ScheduleResponse getSchedule(Long scheduleId);

    ScheduleResponse updateSchedule(Long scheduleId, UpdateScheduleRequest request);

    void deleteSchedule(Long scheduleId);
}
