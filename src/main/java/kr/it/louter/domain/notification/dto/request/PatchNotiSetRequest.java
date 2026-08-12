package kr.it.louter.domain.notification.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatchNotiSetRequest {
    @NotNull
    @Pattern(
            regexp = "mentoringEnabled|commentEnabled|scheduleEnabled"
                    + "|pushEnabled|inAppEnabled|emailEnabled",
            message = "지원하지 않는 알림 설정입니다."
    )
    @Schema(
            requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {
                    "mentoringEnabled",
                    "commentEnabled",
                    "scheduleEnabled",
                    "pushEnabled",
                    "inAppEnabled",
                    "emailEnabled"
            },
            example = "pushEnabled"
    )
    private String setting;

    @NotNull
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean enabled;
}
