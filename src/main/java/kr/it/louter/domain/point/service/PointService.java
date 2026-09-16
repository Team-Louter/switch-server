package kr.it.louter.domain.point.service;

import kr.it.louter.domain.point.dto.response.PointHistoryPageResponse;
import kr.it.louter.domain.point.entity.PointType;
import org.springframework.data.domain.Pageable;

public interface PointService {
    boolean grantPoint(Long userId, PointType pointType, Long referenceId);

    boolean spendPoint(
            Long userId,
            int amount,
            PointType pointType,
            Long referenceId,
            String description
    );

    PointHistoryPageResponse getPointHistories(Long userId, Pageable pageable);
}
