package kr.it.louter.domain.notification.repository;

import kr.it.louter.domain.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface NotiRepository extends JpaRepository<Notification, Long> {
    @EntityGraph(attributePaths = "actor")
    Page<Notification> findAllByUser_UserId(Long userId, Pageable pageable);

    Optional<Notification> findByNotificationIdAndUser_UserId(Long notificationId, Long userId);

    long countByUser_UserIdAndIsReadFalse(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Notification notification
               set notification.isRead = true,
                   notification.readAt = :readAt
             where notification.user.userId = :userId
               and notification.isRead = false
            """)
    int markAllAsRead(
            @Param("userId") Long userId,
            @Param("readAt") LocalDateTime readAt
    );
}
