package kr.it.louter.domain.discord.scheduler;

import kr.it.louter.domain.discord.service.DiscordWebhookService;
import kr.it.louter.domain.study.service.StudyReminderTargetService;
import kr.it.louter.domain.study.service.StudyReminderTargets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "discord.study-reminder",
        name = "enabled",
        havingValue = "true"
)
public class DiscordStudyReminderScheduler {
    private static final ZoneId SEOUL_ZONE_ID = ZoneId.of("Asia/Seoul");

    private final StudyReminderTargetService targetService;
    private final DiscordWebhookService discordWebhookService;

    @Scheduled(cron = "0 30 14 * * FRI", zone = "Asia/Seoul")
    public void sendDiscordStudyReminder() {
        LocalDate today = LocalDate.now(SEOUL_ZONE_ID);

        Optional<StudyReminderTargets> optionalTargets =
                targetService.findTargets(today);

        if (optionalTargets.isEmpty()) {
            log.info(
                    "Discord 학습일지 리마인더 생략 - 해당 날짜에 마감되는 주차 없음, date={}",
                    today
            );
            return;
        }

        StudyReminderTargets targets = optionalTargets.get();

        if (targets.unsubmittedUsers().isEmpty()) {
            log.info(
                    "Discord 학습일지 리마인더 생략 - 미제출자 없음, "
                            + "year={}, month={}, weekNumber={}",
                    targets.year(),
                    targets.month(),
                    targets.weekNumber()
            );
            return;
        }

        discordWebhookService.sendStudyReminder(targets);
    }
}
