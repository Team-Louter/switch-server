package kr.it.louter.domain.study.repository;

import kr.it.louter.domain.study.entity.ClubReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClubReportRepository extends JpaRepository<ClubReport, Long> {
    Optional<ClubReport> findByMonthAndWeekNumber(Integer month, Integer weekNumber);
    List<ClubReport> findAllByOrderByMonthAscWeekNumberAsc();
}
