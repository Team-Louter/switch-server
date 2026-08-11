package kr.it.louter.domain.typing.repository;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingResult;
import kr.it.louter.domain.typing.entity.TypingRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TypingRoundRepository extends JpaRepository<TypingRound, Long> {
    Optional<TypingRound> findFirstByUserAndResultIsNotNullOrderByResultCreatedAtDesc(User user);

    @Query("""
            SELECT
                r.user.userId AS userId,
                r.user.userName AS userName,
                MAX(result.averageSpeed) AS averageSpeed
            FROM TypingRound r
            JOIN r.result result
            WHERE r.problemType = :problemType
            GROUP BY r.user.userId, r.user.userName
            ORDER BY MAX(result.averageSpeed) DESC
            """)
    List<TypingRankingProjection> findBestRankingByProblemType(@Param("problemType") TypingProblemType problemType);

    Integer countByUser_UserIdAndResultIsNotNull(Long userId);

    interface TypingRankingProjection {
        Long getUserId();
        String getUserName();
        BigDecimal getAverageSpeed();
    }
}
