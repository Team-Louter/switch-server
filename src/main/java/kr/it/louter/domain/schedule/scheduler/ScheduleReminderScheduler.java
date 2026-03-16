package kr.it.louter.domain.schedule.scheduler;

import kr.it.louter.domain.fcm.service.FirebaseService;
import kr.it.louter.domain.schedule.dto.request.ScheduleEmailRequest;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class ScheduleReminderScheduler {
    private final ScheduleRepository scheduleRepository;
    private final FirebaseService firebaseService;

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

        List<ScheduleEmailRequest> requests = schedules.stream()
                .flatMap(schedule -> schedule.getScheduleUsers().stream()
                        .map(su -> ScheduleEmailRequest.builder()
                                .userEmail(su.getUser().getUserEmail())
                                .userName(su.getUser().getUserName())
                                .scheduleTitle(schedule.getTitle())
                                .scheduleContent(schedule.getContent())
                                .scheduleDate(tomorrowStart)
                                .build()))
                .toList();

        List<String> fcmTokens = schedules.stream()
                .flatMap(schedule -> schedule.getScheduleUsers().stream()
                        .map(su -> su.getUser().getFcmToken()))
                .filter(token -> token != null && !token.isBlank())  // 토큰 없는 유저 제외
                .toList();

        firebaseService.sendBatch(requests, fcmTokens);

        log.info("일정 알림 스케줄러 종료");
    }

    private boolean isDateInScheduleRange(Schedule schedule, LocalDateTime tomorrowStart, LocalDateTime tomorrowEnd) {
        return !schedule.getEndDate().isBefore(tomorrowStart) &&
                !schedule.getStartDate().isAfter(tomorrowEnd);
    }
}
