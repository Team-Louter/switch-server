package kr.it.louter.domain.comment.repository;

import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.post.repository.PostCountProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    // 부모 댓글만 조회
    List<Comment> findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(Long postId);

    // 대댓글 조회
    List<Comment> findByParent_CommentIdOrderByCreatedAtAsc(Long commentId);

    // 특정 유저가 작성한 댓글 조회
    Page<Comment> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // 특정 게시글의 전체 댓글 수
    int countByPost_PostId(Long postId);

    // 게시글별 댓글 수 일괄 조회
    @Query("""
        select c.post.postId as postId, count(c) as totalCount
        from Comment c
        where c.post.postId in :postIds
        group by c.post.postId
    """)
    List<PostCountProjection> findCommentCountsByPostIds(@Param("postIds") Collection<Long> postIds);

    // 자손 노드 수
    int countByParent_CommentId(Long commentId);

    // 특정 유저가 작성한 댓글 개수 조회
    long countByUser_UserId(Long userId);
}
