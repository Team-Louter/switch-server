package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;

public interface EmailNotificationService {
    void send(User receiver, String title, String content);
}
