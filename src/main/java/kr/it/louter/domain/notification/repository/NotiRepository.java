package kr.it.louter.domain.notification.repository;

import kr.it.louter.domain.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotiRepository extends JpaRepository<Notification, Long> {
    @EntityGraph(attributePaths = "actor")
    Page<Notification> findAllByUser_UserId(Long userId, Pageable pageable);

    Optional<Notification> findByNotificationIdAndUser_UserId(Long notificationId, Long userId);
}
