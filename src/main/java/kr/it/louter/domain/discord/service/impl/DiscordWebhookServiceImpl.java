package kr.it.louter.domain.discord.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.discord.config.DiscordStudyReminderProperties;
import kr.it.louter.domain.discord.dto.request.DiscordWebhookRequest;
import kr.it.louter.domain.discord.service.DiscordWebhookService;
import kr.it.louter.domain.study.service.StudyReminderTargets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Service
@ConditionalOnProperty(
        prefix = "discord.study-reminder",
        name = "enabled",
        havingValue = "true"
)
public class DiscordWebhookServiceImpl implements DiscordWebhookService {
    private static final int MAX_MESSAGE_LENGTH = 2_000;
    private static final int MAX_MENTIONS_PER_MESSAGE = 100;

    private static final Pattern DISCORD_USER_ID_PATTERN = Pattern.compile("\\d{17,20}");

    private final RestClient restClient;
    private final URI webhookUri;

    public DiscordWebhookServiceImpl(
            @Qualifier("discordWebhookRestClient")
            RestClient restClient,
            DiscordStudyReminderProperties properties
    ) {
        this.restClient = restClient;
        this.webhookUri = URI.create(properties.getWebhookUrl());
    }

    @Override
    public void sendStudyReminder(StudyReminderTargets targets) throws RestClientResponseException {
        List<String> discordUserIds = collectValidDiscordUserIds(
                targets.unsubmittedUsers()
        );

        if (discordUserIds.isEmpty()) {
            log.warn(
                    "Discord 학습일지 리마인더 생략 - 유효한 Discord ID 없음, "
                            + "year={}, month={}, weekNumber={}",
                    targets.year(),
                    targets.month(),
                    targets.weekNumber()
            );
            return;
        }

        String reminderMessage = createReminderMessage(targets);
        List<List<String>> batches = createBatches(
                discordUserIds,
                reminderMessage
        );

        int successCount = 0;
        int failureCount = 0;

        for (int index = 0; index < batches.size(); index++) {
            List<String> batch = batches.get(index);
            DiscordWebhookRequest request = createRequest(
                    batch,
                    reminderMessage
            );

            try {
                restClient.post()
                        .uri(webhookUri)
                        .body(request)
                        .retrieve()
                        .toBodilessEntity();

                successCount++;
            } catch (RestClientException exception) {
                failureCount++;

                // RestClientException 메시지에 요청 URL이 포함될 수 있어 예외 타입만 기록한다.
                log.error(
                        "Discord Webhook 연결 실패 - batch={}/{}, exceptionType={}",
                        index + 1,
                        batches.size(),
                        exception.getClass().getSimpleName()
                );
            }
        }

        log.info(
                "Discord 학습일지 리마인더 처리 완료 - "
                        + "year={}, month={}, weekNumber={}, mentionCount={}, "
                        + "successBatchCount={}, failureBatchCount={}",
                targets.year(),
                targets.month(),
                targets.weekNumber(),
                discordUserIds.size(),
                successCount,
                failureCount
        );
    }

    private List<String> collectValidDiscordUserIds(List<User> users) {
        Set<String> validIds = new LinkedHashSet<>();

        for (User user : users) {
            String discordUserId = user.getDiscordUserId();

            if (discordUserId == null
                    || !DISCORD_USER_ID_PATTERN.matcher(discordUserId.trim()).matches()) {
                log.warn(
                        "Discord 학습일지 멘션 제외 - Discord ID 누락 또는 형식 오류, "
                                + "userId={}, userName={}",
                        user.getUserId(),
                        user.getUserName()
                );
                continue;
            }

            validIds.add(discordUserId.trim());
        }

        return List.copyOf(validIds);
    }

    private String createReminderMessage(StudyReminderTargets targets) {
        return "%d년 %d월 %d주차 학습일지를 작성하지 않았습니다. "
                .formatted(
                        targets.year(),
                        targets.month(),
                        targets.weekNumber()
                )
                + "최대한 빨리 작성해 주시기 바랍니다.";
    }

    private List<List<String>> createBatches(
            List<String> discordUserIds,
            String reminderMessage
    ) {
        List<List<String>> batches = new ArrayList<>();
        List<String> currentBatch = new ArrayList<>();

        // 멘션 목록과 본문 사이의 줄바꿈 두 글자를 포함한다.
        int currentContentLength = reminderMessage.length() + 2;

        for (String discordUserId : discordUserIds) {
            String mention = createMention(discordUserId);
            int separatorLength = currentBatch.isEmpty() ? 0 : 1;
            int nextLength = currentContentLength
                    + separatorLength
                    + mention.length();

            boolean mentionLimitExceeded =
                    currentBatch.size() >= MAX_MENTIONS_PER_MESSAGE;

            boolean contentLimitExceeded =
                    nextLength > MAX_MESSAGE_LENGTH;

            if (mentionLimitExceeded || contentLimitExceeded) {
                batches.add(List.copyOf(currentBatch));
                currentBatch.clear();
                currentContentLength = reminderMessage.length() + 2;
                separatorLength = 0;
            }

            currentBatch.add(discordUserId);
            currentContentLength += separatorLength + mention.length();
        }

        if (!currentBatch.isEmpty()) {
            batches.add(List.copyOf(currentBatch));
        }

        return List.copyOf(batches);
    }

    private DiscordWebhookRequest createRequest(
            List<String> discordUserIds,
            String reminderMessage
    ) {
        String mentions = discordUserIds.stream()
                .map(this::createMention)
                .reduce((left, right) -> left + " " + right)
                .orElseThrow();

        String content = mentions + "\n\n" + reminderMessage;

        return DiscordWebhookRequest.of(
                content,
                discordUserIds
        );
    }

    private String createMention(String discordUserId) {
        return "<@" + discordUserId + ">";
    }
}
