package kr.it.louter.domain.heart.repository;

import kr.it.louter.domain.heart.entity.Heart;
import kr.it.louter.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HeartRepository extends JpaRepository<Heart, Long> {
    // 하트가 존재 확인
    boolean existsByUser_UserIdAndPost_PostId(Long userId, Long postId);

    // User와 post로 heart찾기
    Optional<Heart> findByUser_UserIdAndPost_PostId(Long userId, Long postId);

    // 특정 게시글의 전체 하트 수
    int countByPost_PostId(Long postId);

    // 특정 유저가 누른 하트 조회
    Page<Heart> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 특정 유저가 받은 좋아요 총합
    long countByPost_User_UserId(Long userId);

    // 특정 유저가 누른 하트 개수 조회
    long countByUser_UserId(Long userId);

    // 게시글별 하트 조회
    List<Heart> findByPost_PostId(Long postId);

    Long post(Post post);
}
