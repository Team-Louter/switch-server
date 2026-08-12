package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.dto.request.PatchNotiSetRequest;
import kr.it.louter.domain.notification.dto.request.UpdateNotiSetRequest;
import kr.it.louter.domain.notification.dto.request.UpdateNotiTypeRequest;
import kr.it.louter.domain.notification.dto.response.NotiSetResponse;
import kr.it.louter.domain.notification.entity.NotificationSetting;

public interface NotiSetService {
    NotiSetResponse getSettings();

    NotiSetResponse updateNotificationSettings(UpdateNotiSetRequest request);

    NotiSetResponse updateNotificationTypeSettings(UpdateNotiTypeRequest request);

    NotiSetResponse updateSingleSetting(PatchNotiSetRequest request);
}
