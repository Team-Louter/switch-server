package kr.it.louter.domain.discord.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class DiscordWebhookRequest {
    private String content;

    @JsonProperty("allowed_mentions")
    private AllowedMentions allowedMentions;

    public static DiscordWebhookRequest of(
            String content,
            List<String> discordUserIds
    ) {
        return DiscordWebhookRequest.builder()
                .content(content)
                .allowedMentions(
                        AllowedMentions.builder()
                                .users(List.copyOf(discordUserIds))
                                .build()
                )
                .build();
    }

    @Getter
    @Setter
    @Builder
    public static class AllowedMentions {
        private List<String> users;
    }
}
