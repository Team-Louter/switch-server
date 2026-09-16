package kr.it.louter.domain.point.service.impl;

import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {
    private final UserRepository userRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean grantPoint(Long userId, PointType pointType) {
        int updatedRows = switch (pointType) {
            case SIGN_UP -> userRepository.grantSignupPointOnce(
                    userId,
                    pointType.getAmount()
            );

            case GITHUB_REGISTERED -> userRepository.grantGithubPointOnce(
                    userId,
                    pointType.getAmount()
            );

            case LINKEDIN_REGISTERED -> userRepository.grantLinkedinPointOnce(
                    userId,
                    pointType.getAmount()
            );

            default -> userRepository.increasePoint(
                    userId,
                    pointType.getAmount()
            );
        };

        return updatedRows == 1;

    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean spendPoint(Long userId, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("차감 포인트는 0보다 커야 합니다.");
        }

        return userRepository.decreasePointIfEnough(userId, amount) == 1;
    }
}

