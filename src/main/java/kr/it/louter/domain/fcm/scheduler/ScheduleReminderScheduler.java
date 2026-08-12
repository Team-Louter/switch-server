package kr.it.louter.domain.fcm.scheduler;

import kr.it.louter.domain.fcm.dto.request.FcmMessageRequest;
import kr.it.louter.domain.fcm.service.FirebaseService;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.NotificationTargetType;
import kr.it.louter.domain.notification.service.EmailNotificationService;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import kr.it.louter.domain.notification.service.NotiDispatchService;
import kr.it.louter.domain.notification.service.NotificationContext;
import kr.it.louter.domain.notification.service.PushNotificationService;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class ScheduleReminderScheduler {
    private final ScheduleRepository scheduleRepository;
    private final FirebaseService firebaseService;
    private final NotiDispatchService notiDispatchService;

    @Scheduled(cron = "0 0 17 * * *", zone = "Asia/Seoul")
    @Transactional
    public void sendScheduleReminder() {
        log.info("일정 알림 시작");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowStart = now.plusDays(1).toLocalDate().atStartOfDay();
        LocalDateTime tomorrowEnd = tomorrowStart.plusDays(1).minusSeconds(1);
        List<Schedule> schedules = scheduleRepository.findAll().stream()
                .filter(schedule -> isDateInScheduleRange(schedule, tomorrowStart, tomorrowEnd))
                .toList();

        log.info("내일({}) 진행되는 일정 {}개 발견", tomorrowStart.toLocalDate(), schedules.size());

        schedules.forEach(schedule -> schedule.getScheduleUsers().stream()
                .map(ScheduleUser::getUser)
                .distinct()
                .forEach(user -> notiDispatchService.send(
                        user,
                        NotiType.SCHEDULE,
                        "[일정 알림] " + schedule.getTitle(),
                        schedule.getContent(),
                        NotificationContext.actor(
                                user,
                                NotificationTargetType.SCHEDULE,
                                schedule.getScheduleId(),
                                null
                        )
                )));

        log.info("일정 알림 스케줄러 종료");
    }

    private boolean isDateInScheduleRange(Schedule schedule, LocalDateTime tomorrowStart, LocalDateTime tomorrowEnd) {
        return !schedule.getEndDate().isBefore(tomorrowStart) &&
                !schedule.getStartDate().isAfter(tomorrowEnd);
    }
}
