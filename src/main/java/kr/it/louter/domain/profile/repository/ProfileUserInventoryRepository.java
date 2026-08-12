package kr.it.louter.domain.profile.repository;

import kr.it.louter.domain.profile.entity.ProfileUserInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfileUserInventoryRepository extends JpaRepository<ProfileUserInventory, Long> {
    // 사용자가 보유한 아이템 ID를 조회한다.
    @Query("select p.item.itemId from ProfileUserInventory p where p.user.userId = :userId")
    List<Long> findItemIdsByUserId(@Param("userId") Long userId);

    // 사용자의 아이템 보유 여부 확인
    @Query("select count(p) > 0 from ProfileUserInventory p " +
            "where p.user.userId = :userId and p.item.itemId = :itemId")
    boolean existsByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);
}
