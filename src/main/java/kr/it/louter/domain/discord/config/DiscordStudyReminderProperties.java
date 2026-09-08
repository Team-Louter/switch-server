package kr.it.louter.domain.discord.config;

import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "discord.study-reminder")
public class DiscordStudyReminderProperties {
    private boolean enabled = false;
    private String webhookUrl = "";

    @AssertTrue(message = "Discord 학습일지 리마인더 활성화 시 유효한 Discord Webhook URL이 필요합니다.")
    public boolean isWebhookUrlValid() {
        if (!enabled) {
            return true;
        }

        if (webhookUrl == null || webhookUrl.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(webhookUrl);
            String host = uri.getHost();

            return "https".equalsIgnoreCase(uri.getScheme())
                    && host != null
                    && (
                    host.equalsIgnoreCase("discord.com")
                            || host.endsWith(".discord.com")
            )
                    && uri.getPath() != null
                    && uri.getPath().startsWith("/api/webhooks/");
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
