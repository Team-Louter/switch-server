package kr.it.louter.domain.mentoring.repository;

import jdk.jshell.Snippet;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentoringQuestionRepository extends JpaRepository<MentoringQuestion, Long> {
    @Override
    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    List<MentoringQuestion> findAll();

    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    List<MentoringQuestion> findAllByMentoring_MentoringIdAndUser_UserId(Long mentoringId, Long userId);

    Integer countByStatus(QuestionStatus status);

    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    List<MentoringQuestion> findAllByMentoring_MentoringIdInOrderByCreatedAtDesc(List<Long> mentoringIds);

    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    @Query("""
            select q
            from MentoringQuestion q
            where q.questionId = :questionId
            """)
    Optional<MentoringQuestion> findDetailByQuestionId(@Param("questionId") Long questionId);
}
