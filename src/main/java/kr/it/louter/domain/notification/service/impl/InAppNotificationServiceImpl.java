package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.notification.dto.response.NotificationResponse;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.Notification;
import kr.it.louter.domain.notification.exception.NotificationNotFoundException;
import kr.it.louter.domain.notification.repository.NotiRepository;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import kr.it.louter.domain.notification.service.NotificationContext;
import kr.it.louter.global.properties.AwsS3Properties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class InAppNotificationServiceImpl implements InAppNotificationService {
    private final NotiRepository notiRepository;
    private final AuthService authService;
    private final FileService fileService;
    private final AwsS3Properties awsS3Properties;
    private static final int MAX_CONTENT_LENGTH= 300;

    @Override
    @Transactional
    public void save(
            User receiver,
            NotiType notiType,
            String title,
            String content,
            NotificationContext context
    ) {
        if (receiver == null ) {
            return;
        }

        NotificationContext metadata = context == null
                ? NotificationContext.system()
                : context;

        Notification notification = Notification.builder()
                .user(receiver)
                .notiType(notiType)
                .title(title)
                .content(createContent(content))
                .actor(metadata.actor())
                .actorAnonymous(metadata.anonymousActor())
                .actorDisplayName(metadata.actorDisplayName())
                .targetType(metadata.targetType())
                .targetId(metadata.targetId())
                .targetParentId(metadata.targetParentId())
                .build();

        notiRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        String defaultProfileKey = awsS3Properties.getS3().getDefaultProfileKey();

        return notiRepository.findAllByUser_UserId(currentUser.getUserId(), pageable)
                .map(notification -> NotificationResponse.from(
                        notification,
                        fileService::resolveFileUrl,
                        defaultProfileKey
                ));
    }

    @Override
    @Transactional
    public void readNotification(Long notificationId) {
        User currentUser = authService.getCurrentUser();

        Notification notification = notiRepository.findByNotificationIdAndUser_UserId(notificationId, currentUser.getUserId())
                .orElseThrow(() -> new NotificationNotFoundException("해당 알림을 찾을 수 없습니다."));

        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        User currentUser = authService.getCurrentUser();

        Notification notification = notiRepository.findByNotificationIdAndUser_UserId(notificationId, currentUser.getUserId())
                .orElseThrow(() -> new NotificationNotFoundException("해당 알림을 찾을 수 없습니다."));
        notiRepository.delete(notification);
    }

    private String createContent(String content) {
        if (content == null || content.isBlank()) {
            return "새 알림이 있습니다.";
        }

        if (content.length() <= MAX_CONTENT_LENGTH) {
            return content;
        }

        return content.substring(0, MAX_CONTENT_LENGTH - 3) + "...";
    }
}
