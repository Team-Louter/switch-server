package kr.it.louter.domain.notification.repository;

import kr.it.louter.domain.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotiRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByUser_UserIdOrderByCreatedAtDesc(Long userId);

    Optional<Notification> findByNotificationIdAndUser_UserId(Long notificationId, Long userId);
}
