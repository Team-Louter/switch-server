package kr.it.louter.domain.notification.repository;

import kr.it.louter.domain.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotiRepository extends JpaRepository<Notification, Long> {
}
