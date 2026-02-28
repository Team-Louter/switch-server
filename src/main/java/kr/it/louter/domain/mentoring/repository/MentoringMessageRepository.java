package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MentoringMessageRepository extends JpaRepository<MentoringMessage, Long> {
    void deleteAllByQuestion(MentoringQuestion question);
}
