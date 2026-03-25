package kr.it.louter.domain.schedule.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.schedule.dto.request.CreateScheduleRequest;
import kr.it.louter.domain.schedule.dto.request.UpdateScheduleRequest;
import kr.it.louter.domain.schedule.dto.response.ScheduleResponse;
import kr.it.louter.domain.schedule.service.ScheduleService;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/schedules")
public class ScheduleController {
    private final ScheduleService scheduleService;

    @PostMapping
    public ScheduleResponse createSchedule(@RequestBody @Valid CreateScheduleRequest request) {
        return scheduleService.createSchedule(request);
    }

    @GetMapping
    public List<ScheduleResponse> getSchedules() {
        return scheduleService.getSchedules();
    }

    @GetMapping("/{scheduleId}")
    public ScheduleResponse getSchedule(@PathVariable Long scheduleId) {
        return scheduleService.getSchedule(scheduleId);
    }

    @PutMapping("/{scheduleId}")
    public ScheduleResponse updateSchedule(
            @PathVariable Long scheduleId,
            @RequestBody @Valid UpdateScheduleRequest request) {
        return scheduleService.updateSchedule(scheduleId, request);
    }

    @DeleteMapping("/{scheduleId}")
    public void deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
    }
}
