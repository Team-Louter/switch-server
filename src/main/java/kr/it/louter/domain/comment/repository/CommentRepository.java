package kr.it.louter.domain.comment.repository;

import kr.it.louter.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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

    // 자손 노드 수
    int countByParent_CommentId(Long commentId);

    // 특정 유저가 작성한 댓글 개수 조회
    long countByUser_UserId(Long userId);
}
