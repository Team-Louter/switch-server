package kr.it.louter.domain.fcm.scheduler;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.notification.service.PushNotificationService;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.StudyReminderTargetService;
import kr.it.louter.domain.study.service.StudyReminderTargets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class StudyReminderScheduler {
    private static final ZoneId SEOUL_ZONE_ID = ZoneId.of("Asia/Seoul");
    private final StudyReminderTargetService targetService;
    private final PushNotificationService pushNotificationService;

    @Scheduled(cron = "0 0 10 * * FRI", zone = "Asia/Seoul")
    @SchedulerLock(
            name = "sendStudyReminder",
            lockAtMostFor = "5m",
            lockAtLeastFor = "1m"
    )
    @Transactional(readOnly = true)
    public void sendStudyReminder() {
        LocalDate today = LocalDate.now(SEOUL_ZONE_ID);

        Optional<StudyReminderTargets> optionalTargets =
                targetService.findTargets(today);

        if (optionalTargets.isEmpty()) {
            log.info(
                    "학습일지 FCM 리마인더 생략 - 해당 날짜에 마감되는 주차 없음, date={}",
                    today
            );
            return;
        }

        StudyReminderTargets targets = optionalTargets.get();

        targets.unsubmittedUsers().forEach(user ->
                pushNotificationService.send(
                        user,
                        "학습일지 제출 알림",
                        "이번 주 학습일지를 아직 제출하지 않았어요. 빠르게 작성해주세요."
                )
        );

        log.info(
                "학습일지 FCM 리마인더 발송 완료 - year={}, month={}, weekNumber={}, targetCount={}",
                targets.year(),
                targets.month(),
                targets.weekNumber(),
                targets.unsubmittedUsers().size()
        );
    }
}
