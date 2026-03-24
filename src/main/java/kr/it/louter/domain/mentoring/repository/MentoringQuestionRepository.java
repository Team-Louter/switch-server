package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MentoringQuestionRepository extends JpaRepository<MentoringQuestion, Long> {
    @Override
    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    List<MentoringQuestion> findAll();

    @EntityGraph(attributePaths = {"mentoring", "user", "files"})
    List<MentoringQuestion> findAllByMentoring_MentoringIdAndUser_UserId(Long mentoringId, Long userId);
}
