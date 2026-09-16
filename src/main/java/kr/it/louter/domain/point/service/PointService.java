package kr.it.louter.domain.point.service;

import kr.it.louter.domain.point.entity.PointType;

public interface PointService {
    boolean grantPoint(Long userId, PointType pointType, Long referenceId);

    boolean spendPoint(
            Long userId,
            int amount,
            PointType pointType,
            Long referenceId,
            String description
    );
}
