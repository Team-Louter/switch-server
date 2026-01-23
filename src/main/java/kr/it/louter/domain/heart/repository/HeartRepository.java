package kr.it.louter.domain.heart.repository;

import kr.it.louter.domain.heart.entity.Heart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HeartRepository extends JpaRepository<Heart, Long> {
    // 하트가 존재 확인
    boolean existsByUser_UserIdAndPost_PostId(Long userId, Long postId);

    // 특정 게시글의 전체 하트 수
    int countByPost_PostId(Long postId);
}
