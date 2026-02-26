package kr.it.louter.domain.auth.repository;

import kr.it.louter.domain.auth.entity.Nickname;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NicknameRepository extends JpaRepository<Nickname, Long> {
    @Query("SELECT n FROM Nickname n ORDER BY RAND()")
    List<Nickname> findRandomNicknames(Pageable pageable);
}
