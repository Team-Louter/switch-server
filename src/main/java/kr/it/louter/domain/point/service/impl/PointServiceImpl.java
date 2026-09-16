package kr.it.louter.domain.point.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.point.dto.response.PointHistoryPageResponse;
import kr.it.louter.domain.point.dto.response.PointHistoryResponse;
import kr.it.louter.domain.point.entity.PointHistory;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.repository.PointHistoryRepository;
import kr.it.louter.domain.point.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {
    private static final ZoneId SERVICE_ZONE_ID = ZoneId.of("Asia/Seoul");

    private final UserRepository userRepository;
    private final PointHistoryRepository pointHistoryRepository;

    @Override
    @Transactional
    public boolean grantPoint(Long userId, PointType pointType, Long referenceId) {
        validatePointType(pointType);
        validateReferenceId(referenceId);

        int amount = pointType.getAmount();
        if (amount <= 0) {
            throw new IllegalArgumentException("지급 포인트는 0보다 커야 합니다.");
        }

        User user = findUserForPointUpdate(userId);
        if (hasPointHistory(userId, pointType, referenceId)) {
            return false;
        }

        user.earnPoints(amount);
        pointHistoryRepository.save(createHistory(
                user,
                pointType,
                amount,
                referenceId,
                null
        ));

        return true;
    }

    @Override
    @Transactional
    public boolean spendPoint(
            Long userId,
            int amount,
            PointType pointType,
            Long referenceId,
            String description
    ) {
        validatePointType(pointType);

        if (amount <= 0) {
            throw new IllegalArgumentException("차감 포인트는 0보다 커야 합니다.");
        }

        validateReferenceId(referenceId);

        User user = findUserForPointUpdate(userId);
        if (hasPointHistory(userId, pointType, referenceId)) {
            return false;
        }

        if (!user.spendPoints(amount)) {
            return false;
        }

        pointHistoryRepository.save(createHistory(
                user,
                pointType,
                -amount,
                referenceId,
                description
        ));

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public PointHistoryPageResponse getPointHistories(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));

        Page<PointHistoryResponse> histories = pointHistoryRepository
                .findAllByUser_UserIdOrderByOccurredAtDescPointHistoryIdDesc(userId, pageable)
                .map(PointHistoryResponse::from);

        int currentPoint = user.getUserPoint() == null ? 0 : user.getUserPoint();
        return PointHistoryPageResponse.of(currentPoint, histories);
    }

    private User findUserForPointUpdate(Long userId) {
        return userRepository.findByIdForPointUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));
    }

    private boolean hasPointHistory(Long userId, PointType pointType, Long referenceId) {
        return pointHistoryRepository.existsByUser_UserIdAndPointTypeAndReferenceId(
                userId,
                pointType,
                referenceId
        );
    }

    private PointHistory createHistory(
            User user,
            PointType pointType,
            int amount,
            Long referenceId,
            String description
    ) {
        return PointHistory.builder()
                .user(user)
                .pointType(pointType)
                .amount(amount)
                .referenceId(referenceId)
                .description(description)
                .occurredAt(LocalDateTime.now(SERVICE_ZONE_ID))
                .build();
    }

    private void validateReferenceId(Long referenceId) {
        if (referenceId == null || referenceId <= 0) {
            throw new IllegalArgumentException("포인트 원본 ID는 0보다 커야 합니다.");
        }
    }

    private void validatePointType(PointType pointType) {
        if (pointType == null) {
            throw new IllegalArgumentException("포인트 유형은 필수입니다.");
        }
    }
}
