package kr.it.louter.domain.schedule.repository;

import kr.it.louter.domain.schedule.entity.ScheduleUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleUserRepository extends JpaRepository<ScheduleUser, Long> {
}
