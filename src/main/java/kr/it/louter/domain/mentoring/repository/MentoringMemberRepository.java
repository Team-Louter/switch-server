package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MentoringMemberRepository extends JpaRepository<MentoringMember, Long> {
    @EntityGraph(attributePaths = {"user"})
    List<MentoringMember> findAllByMentoringAndRole(Mentoring mentoring, Role role);

    @EntityGraph(attributePaths = {"user"})
    List<MentoringMember> findAllByMentoring(Mentoring mentoring);

    @EntityGraph(attributePaths = {"user", "mentoring"})
    List<MentoringMember> findAllByRole(Role role);

    @EntityGraph(attributePaths = {"user", "mentoring"})
    List<MentoringMember> findAllByUser_UserIdAndRole(Long userId, Role role);

    @Query("""
        select mm.mentoring
        from MentoringMember mm
        where mm.user.userId = :userId
        order by mm.mentoring.createdAt desc
        """)
    List<Mentoring> findMentoringsByUserId(
            @Param("userId") Long userId
    );

    @EntityGraph(attributePaths = {"user"})
    Optional<MentoringMember> findByMentoringAndUser_UserId(Mentoring mentoring, Long userId);

    void deleteByMentoringAndUser_UserId(Mentoring mentoring, Long userId);


}
