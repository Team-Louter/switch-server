package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.notification.dto.request.UpdateNotiSetRequest;
import kr.it.louter.domain.notification.dto.request.UpdateNotiTypeRequest;
import kr.it.louter.domain.notification.dto.response.NotiSetResponse;
import kr.it.louter.domain.notification.entity.NotificationSetting;
import kr.it.louter.domain.notification.repository.NotiSetRepository;
import kr.it.louter.domain.notification.service.NotiSetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotiSetServiceImpl implements NotiSetService {
    private final NotiSetRepository notiSetRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public NotiSetResponse getSettings() {
        User currentUser = authService.getCurrentUser();
        NotificationSetting setting = getOrCreateSetting(currentUser);
        return NotiSetResponse.from(setting);
    }

    @Override
    @Transactional
    public NotiSetResponse updateNotificationSettings(UpdateNotiSetRequest request) {
        User currentUser = authService.getCurrentUser();
        NotificationSetting setting = getOrCreateSetting(currentUser);

        setting.setMentoringEnabled(request.getMentoringEnabled());
        setting.setCommentEnabled(request.getCommentEnabled());
        setting.setScheduleEnabled(request.getScheduleEnabled());

        return NotiSetResponse.from(setting);
    }

    @Override
    @Transactional
    public NotiSetResponse updateNotificationTypeSettings(UpdateNotiTypeRequest request) {
        User currentUser = authService.getCurrentUser();
        NotificationSetting setting = getOrCreateSetting(currentUser);

        setting.setPushEnabled(request.getPushEnabled());
        setting.setInAppEnabled(request.getInAppEnabled());
        setting.setEmailEnabled(request.getEmailEnabled());

        return NotiSetResponse.from(setting);
    }

    @Override
    public NotificationSetting getOrCreateSetting(User user) {
        return notiSetRepository.findByUser_UserId(user.getUserId())
                .orElseGet(() -> notiSetRepository.save(
                        NotificationSetting.builder()
                                .user(user)
                                .build()
                ));
    }
}
