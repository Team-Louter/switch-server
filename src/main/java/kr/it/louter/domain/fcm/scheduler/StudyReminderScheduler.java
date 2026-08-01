package kr.it.louter.domain.fcm.scheduler;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.notification.service.PushNotificationService;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class StudyReminderScheduler {
    private final StudyRepository studyRepository;
    private final UserRepository userRepository;
    private final PushNotificationService pushNotificationService;

    @Scheduled(cron = "0 0 10 * * FRI", zone = "Asia/Seoul")
    @Transactional(readOnly = true)
    public void sendStudyReminder() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        int month = today.getMonthValue();
        int weekNumber = ((today.getDayOfMonth() - 1) / 7) + 1;

        Set<Long> submittedUserIds = studyRepository.findAllByMonthAndWeekNumber(month,weekNumber)
                .stream()
                .map(Study::getUser)
                .map(User::getUserId)
                .collect(Collectors.toSet());

        userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.MENTEE)
                .filter(user -> !submittedUserIds.contains(user.getUserId()))
                .forEach(user -> pushNotificationService.send(
                        user,
                        "학습일지 제출 알림",
                        "이번 주 학습일지를 아직 제출하지 않았어요. 빠르게 작성해주세요."
                ));
        log.info("학습일지 리마인더 발송 완료 - month={}, weekNumber={}", month, weekNumber);
    }
}
