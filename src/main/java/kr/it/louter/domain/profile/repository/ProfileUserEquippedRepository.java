package kr.it.louter.domain.profile.repository;

import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileUserEquippedRepository extends JpaRepository<ProfileUserEquipped, Long> {
    // 장착된 아이템 조회
    @Query("""
    select p from ProfileUserEquipped p
    left join fetch p.equippedBorder
    left join fetch p.equippedNameColor
    left join fetch p.equippedBadge
    left join fetch p.equippedTitle
    where p.user.userId = :userId
    """)
    Optional<ProfileUserEquipped> findByUserId(@Param("userId") Long userId);
}
