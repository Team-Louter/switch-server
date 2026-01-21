package kr.it.louter.domain.comment.repository;

import kr.it.louter.domain.comment.entity.AnonymousCommentMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnonymousCommentMappingRepository extends JpaRepository<AnonymousCommentMapping, Long> {
    Optional<AnonymousCommentMapping> findByPost_PostIdAndUser_UserId(Long postId, Long userId);
}
