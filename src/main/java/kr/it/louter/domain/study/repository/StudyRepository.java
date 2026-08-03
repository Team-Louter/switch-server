package kr.it.louter.domain.study.repository;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.study.entity.Study;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyRepository extends JpaRepository<Study, Long> {
    List<Study> findAllByUserOrderByMonthAscWeekNumberAsc(User user);
    List<Study> findAllByMonthAndWeekNumber(Integer month, Integer weekNumber);
    List<Study> findAllByYearAndMonthAndWeekNumber(Integer year, Integer month, Integer weekNumber);
    Optional<Study> findByUserAndYearAndMonthAndWeekNumber(User user, Integer year, Integer month, Integer weekNumber);

    List<Study> findAllByUserAndYearAndMonthOrderByWeekNumberAsc(User user, Integer year, Integer month);
}
