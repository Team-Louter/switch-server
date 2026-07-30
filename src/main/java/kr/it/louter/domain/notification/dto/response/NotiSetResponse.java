package kr.it.louter.domain.notification.dto.response;

import kr.it.louter.domain.notification.entity.NotificationSetting;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotiSetResponse {
    private Boolean mentoringEnabled;
    private Boolean commentEnabled;
    private Boolean scheduleEnabled;
    private Boolean pushEnabled;
    private Boolean inAppEnabled;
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
