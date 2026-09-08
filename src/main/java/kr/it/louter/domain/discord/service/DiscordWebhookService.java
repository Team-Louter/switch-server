package kr.it.louter.domain.discord.service;

import kr.it.louter.domain.study.service.StudyReminderTargets;
import org.springframework.web.client.RestClientResponseException;

public interface DiscordWebhookService {
    void sendStudyReminder(StudyReminderTargets targets) throws RestClientResponseException;
}
