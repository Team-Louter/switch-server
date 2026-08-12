package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.NotificationSetting;
import kr.it.louter.domain.notification.repository.NotiSetRepository;
import kr.it.louter.domain.notification.service.EmailNotificationService;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import kr.it.louter.domain.notification.service.NotiDispatchService;
import kr.it.louter.domain.notification.service.NotificationContext;
import kr.it.louter.domain.notification.service.PushNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotiDispatchServiceImpl implements NotiDispatchService {
    private final NotiSetRepository notiSetRepository;
    private final PushNotificationService pushNotificationService;
    private final InAppNotificationService inAppNotificationService;
    private final EmailNotificationService emailNotificationService;

    @Override
    public void send(
            User receiver,
            NotiType notiType,
            String title,
            String content,
            NotificationContext context
    ) {
        if (receiver == null) {
            return;
        }
        NotificationSetting setting = getOrCreateSetting(receiver);

        if (!isNotificationEnabled(setting, notiType)) {
            return;
        }

        if (setting.getPushEnabled()) {
            pushNotificationService.send(receiver, title, content);
        }

        if (setting.getInAppEnabled()) {
            inAppNotificationService.save(receiver, notiType, title, content, context);
        }

        if (setting.getEmailEnabled()) {
            emailNotificationService.send(receiver, title, content);
        }
    }

    private NotificationSetting getOrCreateSetting(User user) {
        return notiSetRepository.findByUser_UserId(user.getUserId())
                .orElseGet(() -> notiSetRepository.save(
                        NotificationSetting.builder()
                                .user(user)
                                .build()
                ));
    }

    private boolean isNotificationEnabled(NotificationSetting setting, NotiType notiType) {
        return switch (notiType) {
            case MENTORING -> setting.getMentoringEnabled();
            case COMMENT -> setting.getCommentEnabled();
            case SCHEDULE -> setting.getScheduleEnabled();
        };
    }
}
