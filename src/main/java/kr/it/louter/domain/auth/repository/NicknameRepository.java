package kr.it.louter.domain.auth.repository;

import kr.it.louter.domain.auth.entity.Nickname;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NicknameRepository extends JpaRepository<Nickname, Long> {
    @Query(value = "SELECT * FROM nickname n " +
            "WHERE n.nickname NOT IN (SELECT u.nickname1 FROM users u WHERE u.nickname1 IS NOT NULL) " +
            "AND n.nickname NOT IN (SELECT u.nickname2 FROM users u WHERE u.nickname2 IS NOT NULL) " +
            "AND n.nickname NOT IN (SELECT u.nickname3 FROM users u WHERE u.nickname3 IS NOT NULL) " +
            "ORDER BY RAND()", nativeQuery = true)
    List<Nickname> findAvailableRandomNicknames(Pageable pageable);
}
