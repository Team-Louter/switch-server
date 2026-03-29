package kr.it.louter.domain.nickname.repository;

import kr.it.louter.domain.nickname.entity.AnonymousNicknameMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface AnonymousNicknameMappingRepository extends JpaRepository<AnonymousNicknameMapping, Long> {
    Optional<AnonymousNicknameMapping> findByUser_UserIdAndPost_PostId(Long userId, Long postId);

    @Query("SELECT a.nickname FROM AnonymousNicknameMapping a")
    Set<String> findAllUsedNicknames();
}
