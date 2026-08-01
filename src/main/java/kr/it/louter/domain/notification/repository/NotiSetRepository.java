package kr.it.louter.domain.notification.repository;

import kr.it.louter.domain.notification.entity.NotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotiSetRepository extends JpaRepository<NotificationSetting, Long> {
    Optional<NotificationSetting> findByUser_UserId(Long userId);
}
