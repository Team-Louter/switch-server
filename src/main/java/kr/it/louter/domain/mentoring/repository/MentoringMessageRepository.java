package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MentoringMessageRepository extends JpaRepository<MentoringMessage, Long> {
    @Override
    @EntityGraph(attributePaths = {"question", "user", "files"})
    List<MentoringMessage> findAll();

    @EntityGraph(attributePaths = {"question", "user", "files"})
    List<MentoringMessage> findAllByQuestion_QuestionIdInOrderByCreatedAtDesc(List<Long> questionIds);

    @EntityGraph(attributePaths = {"user", "files"})
    List<MentoringMessage> findAllByQuestion_QuestionIdOrderByCreatedAtAsc(Long questionId);

    @Query("""
            SELECT m.user.userId AS mentorId, MAX(m.createdAt) AS lastActivityAt
            FROM MentoringMessage m
            WHERE m.user.userId IN :mentorIds
            GROUP BY m.user.userId
            """)
    List<MentorLastActivity> findLastActivitiesByMentorIds(@Param("mentorIds") List<Long> mentorIds);

    @Query("""
            SELECT DISTINCT m
            FROM MentoringMessage m
            JOIN FETCH m.question q
            JOIN FETCH m.user u
            WHERE q.status = :status
              AND m.createdAt = (
                  SELECT MAX(m2.createdAt)
                  FROM MentoringMessage m2
                  WHERE m2.question = q
              )
              AND m.createdAt <= :threshold
              AND EXISTS (
                  SELECT mm.memberId
                  FROM MentoringMember mm
                  WHERE mm.mentoring = q.mentoring
                    AND mm.user = m.user
                    AND mm.role = :mentorRole
              )
            """)
    List<MentoringMessage> findAutoCloseCandidates(
            @Param("status") QuestionStatus status,
            @Param("mentorRole") Role mentorRole,
            @Param("threshold") LocalDateTime threshold
    );

    void deleteAllByQuestion(MentoringQuestion question);

    interface MentorLastActivity {
        Long getMentorId();
        LocalDateTime getLastActivityAt();
    }
}
