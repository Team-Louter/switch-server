package kr.it.louter.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.entity.Notification;
import lombok.Builder;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.function.Function;

@Getter
@Builder
@Schema(description = "알림을 발생시킨 사용자")
public class NotificationActorResponse {
    private static final String ANONYMOUS_PROFILE_KEY = "profiles/anonymous.png";

    @Schema(description = "회원 ID. 익명 사용자는 null", nullable = true, example = "10")
    private Long memberId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "이도연")
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "https://...")
    private String profileImageUrl;

    public static NotificationActorResponse from(
            Notification notification,
            Function<String, String> fileUrlResolver,
            String defaultProfileKey
    ) {
        if (Boolean.TRUE.equals(notification.getActorAnonymous())) {
            String displayName = StringUtils.hasText(notification.getActorDisplayName())
                    ? notification.getActorDisplayName()
                    : "익명";

            return NotificationActorResponse.builder()
                    .memberId(null)
                    .name(displayName)
                    .profileImageUrl(fileUrlResolver.apply(ANONYMOUS_PROFILE_KEY))
                    .build();
        }

        User actor = notification.getActor();
        if (actor == null) {
            return null;
        }

        String profileKey = StringUtils.hasText(actor.getProfileImageUrl())
                ? actor.getProfileImageUrl()
                : defaultProfileKey;

        return NotificationActorResponse.builder()
                .memberId(actor.getUserId())
                .name(actor.getUserName())
                .profileImageUrl(fileUrlResolver.apply(profileKey))
                .build();
    }
}
