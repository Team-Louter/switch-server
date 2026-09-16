package kr.it.louter.domain.comment.repository;

import kr.it.louter.domain.comment.entity.Comment;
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

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(Long postId);

    List<Comment> findByParent_CommentIdOrderByCreatedAtAsc(Long commentId);

    @EntityGraph(attributePaths = {"post", "post.user"})
    Page<Comment> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    int countByPost_PostId(Long postId);

    @Query("""
        select c.post.postId as postId, count(c) as totalCount
        from Comment c
        where c.post.postId in :postIds
        group by c.post.postId
    """)
    List<PostCountProjection> findCommentCountsByPostIds(@Param("postIds") Collection<Long> postIds);

    int countByParent_CommentId(Long commentId);

    long countByUser_UserId(Long userId);

    @Query(value = """
        WITH RECURSIVE descendants AS (
            SELECT c.comment_id
            FROM comments c
            WHERE c.parent_id = :commentId
              AND c.post_id = :postId

            UNION ALL

            SELECT c.comment_id
            FROM comments c
            INNER JOIN descendants d
                ON c.parent_id = d.comment_id
            WHERE c.post_id = :postId
        )
        SELECT COUNT(*)
        FROM descendants
        """, nativeQuery = true)
    long countAllDescendants(
            @Param("postId") Long postId,
            @Param("commentId") Long commentId
    );
}
