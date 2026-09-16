package kr.it.louter.domain.heart.repository;

import kr.it.louter.domain.heart.entity.Heart;
import kr.it.louter.domain.post.repository.PostCountProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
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

    // 게시글별 하트 수 일괄 조회
    @Query("""
        select h.post.postId as postId, count(h) as totalCount
        from Heart h
        where h.post.postId in :postIds
        group by h.post.postId
    """)
    List<PostCountProjection> findLikeCountsByPostIds(@Param("postIds") Collection<Long> postIds);

    // 특정 유저가 하트를 누른 게시글 ID 일괄 조회
    @Query("""
        select h.post.postId
        from Heart h
        where h.user.userId = :userId
            and h.post.postId in :postIds
    """)
    List<Long> findHeartedPostIds(
            @Param("userId") Long userId,
            @Param("postIds") Collection<Long> postIds
    );

    // 특정 유저가 누른 하트 조회
    @EntityGraph(attributePaths = {"post", "post.user"})
    Page<Heart> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 특정 유저가 받은 좋아요 총합
    long countByPost_User_UserId(Long userId);

    // 특정 유저가 누른 하트 개수 조회
    long countByUser_UserId(Long userId);

    // 게시글별 하트 조회
    List<Heart> findByPost_PostId(Long postId);
}
