package kr.it.louter.domain.comment.repository;

import kr.it.louter.domain.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    // 부모 댓글만 조회
    List<Comment> findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(Long postId);

    // 대댓글 조회
    List<Comment> findByParent_CommentIdOrderByCreatedAtAsc(Long commentId);
}
