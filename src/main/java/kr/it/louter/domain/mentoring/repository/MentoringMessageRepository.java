package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MentoringMessageRepository extends JpaRepository<MentoringMessage, Long> {
    @Override
    @EntityGraph(attributePaths = {"question", "user", "files"})
    List<MentoringMessage> findAll();

    void deleteAllByQuestion(MentoringQuestion question);

    @EntityGraph(attributePaths = {"files"})
    List<MentoringMessage> findAllByQuestion(MentoringQuestion question);
}
