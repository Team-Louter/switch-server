package kr.it.louter.domain.mentoring.repository;

import jakarta.persistence.Entity;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import org.aspectj.weaver.patterns.TypePatternQuestions;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface MentoringMessageRepository extends JpaRepository<MentoringMessage, Long> {
    @EntityGraph(attributePaths = {"question", "user", "files"})
    List<MentoringMessage> findAll();

    void deleteAllByQuestion(MentoringQuestion question);

    @EntityGraph(attributePaths = {"question", "user", "files"})
            List<MentoringMessage> findAllByQuestion_QuestionIdInOrderByCreatedAtDesc(List<Long> questionIds);

    @EntityGraph(attributePaths = {"user", "files"})
    List<MentoringMessage> findAllByQuestion_QuestionIdOrderByCreatedAtAsc(Long questionId);

    @Query("""
            SELECT m.user.userId AS mentorId, MAX(m.createdAt) AS recentActivity
            FROM MentoringMessage m
            WHERE m.user.userId IN :mentorIds
              AND EXISTS (
                  SELECT mm.memberId
                  FROM MentoringMember mm
                  WHERE mm.mentoring = m.question.mentoring
                    AND mm.user = m.user
                    AND mm.role = :mentorRole
              )
            GROUP BY m.user.userId
            """)
    List<MentorRecentActivity> findRecentActivities(
            @Param("mentorIds") List<Long> mentorIds,
            @Param("mentorRole") Role mentorRole
    );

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
            AND m.createdAt <= :standard
            AND EXISTS (
                SELECT mm.memberId
                FROM MentoringMember mm
                WHERE mm.mentoring = q.mentoring
                  AND mm.user = m.user
                  AND mm.role = :mentorRole
            )
            """)
    List<MentoringMessage> findAutoClosedCandidates(
            @Param("status") QuestionStatus status,
            @Param("mentorRole") Role mentorRole,
            @Param("standard") LocalDateTime standard
    );

    @EntityGraph(attributePaths = {"files"})
    List<MentoringMessage> findAllByQuestion(MentoringQuestion question);

    interface MentorRecentActivity {
        Long getMentorId();
        LocalDateTime getRecentActivity();
    }
}

