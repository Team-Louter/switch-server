package kr.it.louter.domain.post.repository;

import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {
    // 게시글 전체 조회 - 작성자 fetch join
    @Query(
            value = "select p from Post p join fetch p.user",
            countQuery = "select count(p) from Post p"
    )
    Page<Post> findAllWithUser(Pageable pageable);

    // 특정 유저가 작성한 게시글 조회
    @EntityGraph(attributePaths = "user")
    Page<Post> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 카테고리 별 게시글 조회
    Page<Post> findByPostCategory(PostCategory postCategory, Pageable pageable);

    // 말머리 별 게시글 조회
    Page<Post> findByPostCategoryAndPostTag(PostCategory postCategory, PostTag postTag, Pageable pageable);

    // 게시글 조회 - postId
    Optional<Post> findByPostId(Long postId);

    // 특정 키워드를 제목이나 설명에 포함한 게시글 조회(최신순)
    @Query("""
        select p from Post p
        where p.postTitle like concat('%', :keyword, '%')
            or p.postContent like concat('%', :keyword, '%')
        order by p.postTitle desc
    """)
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 인기글
    @Query("""
        select p from Post p
        left join Heart h on h.post = p
        where p.createdAt >= :since
        group by p
        order by count(h) desc, p.viewers desc, p.createdAt desc
    """)
    List<Post> getPopularPosts(@Param("since") LocalDateTime since, Pageable pageable);

    // 특정 유저가 작성한 게시글 개수 조회
    long countByUser_UserId(Long userId);

    // 조회수 증가 로직
    @Modifying
    @Query("UPDATE Post p SET p.viewers = p.viewers + 1 WHERE p.postId = :postId")
    void increaseViewers(@Param("postId") Long postId);
}
