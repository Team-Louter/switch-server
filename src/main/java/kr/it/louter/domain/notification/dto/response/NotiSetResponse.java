package kr.it.louter.domain.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import kr.it.louter.domain.notification.entity.NotificationSetting;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "알림 설정 응답")
public class NotiSetResponse {
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean mentoringEnabled;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean commentEnabled;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean scheduleEnabled;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean pushEnabled;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean inAppEnabled;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean emailEnabled;

    public static NotiSetResponse from(NotificationSetting setting) {
        return NotiSetResponse.builder()
                .mentoringEnabled(setting.getMentoringEnabled())
                .commentEnabled(setting.getCommentEnabled())
                .scheduleEnabled(setting.getScheduleEnabled())
                .pushEnabled(setting.getPushEnabled())
                .inAppEnabled(setting.getInAppEnabled())
                .emailEnabled(setting.getEmailEnabled())
                .build();
    }
}
