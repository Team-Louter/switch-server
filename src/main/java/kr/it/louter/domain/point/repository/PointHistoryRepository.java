package kr.it.louter.domain.point.repository;

import kr.it.louter.domain.point.entity.PointHistory;
import kr.it.louter.domain.point.entity.PointType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointHistoryRepository extends JpaRepository<PointHistory, Long> {
    boolean existsByUser_UserIdAndPointTypeAndReferenceId(
            Long userId,
            PointType pointType,
            Long referenceId
    );

    Page<PointHistory> findAllByUser_UserIdOrderByOccurredAtDescPointHistoryIdDesc(
            Long userId,
            Pageable pageable
    );
}
