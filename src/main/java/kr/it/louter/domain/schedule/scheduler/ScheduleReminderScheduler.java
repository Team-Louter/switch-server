package kr.it.louter.domain.schedule.scheduler;

import kr.it.louter.domain.schedule.dto.request.ScheduleEmailRequest;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import kr.it.louter.domain.schedule.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleReminderScheduler {
    private final ScheduleRepository scheduleRepository;
    private final ScheduleService scheduleService;

    @Scheduled(cron = "0 0 17 * * *", zone = "Asia/Seoul")
    @Transactional(readOnly = true)
    public void sendScheduleReminder() {
        log.info("일정 알림 시작");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowStart = now.plusDays(1).toLocalDate().atStartOfDay();
        LocalDateTime tomorrowEnd = tomorrowStart.plusDays(1).minusSeconds(1);
        List<Schedule> schedules = scheduleRepository.findAll().stream()
                .filter(schedule -> isDateInScheduleRange(schedule, tomorrowStart, tomorrowEnd))
                .toList();

        log.info("내일({}) 진행되는 일정 {}개 발견", tomorrowStart.toLocalDate(), schedules.size());

        List<ScheduleEmailRequest> emailRequests = schedules.stream()
                .flatMap(schedule -> schedule.getScheduleUsers().stream()
                        .map(scheduleUser -> ScheduleEmailRequest.builder()
                                .userEmail(scheduleUser.getUser().getUserEmail())
                                .userName(scheduleUser.getUser().getUserName())
                                .scheduleTitle(schedule.getTitle())
                                .scheduleContent(schedule.getContent())
                                .scheduleDate(tomorrowStart)
                                .build()))
                .toList();

        log.info("발송할 이메일 {}개 생성 완료", emailRequests.size());

        scheduleService.sendScheduleRemindersBatch(emailRequests);

        log.info("일정 알림 스케줄러 종료");
    }

    private boolean isDateInScheduleRange(Schedule schedule, LocalDateTime tomorrowStart, LocalDateTime tomorrowEnd) {
        return !schedule.getEndDate().isBefore(tomorrowStart) &&
                !schedule.getStartDate().isAfter(tomorrowEnd);
    }
}
