package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.entity.NotiType;

public interface NotiDispatchService {
    void send(
            User user,
            NotiType notiType,
            String title,
            String content,
            NotificationContext context
    );
}
