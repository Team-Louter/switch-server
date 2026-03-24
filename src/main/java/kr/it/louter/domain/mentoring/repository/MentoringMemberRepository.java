package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MentoringMemberRepository extends JpaRepository<MentoringMember, Long> {
    List<MentoringMember> findAllByMentoringAndRole(Mentoring mentoring, Role role);
    void deleteByMentoringAndUser_UserId(Mentoring mentoring, Long userId);
    List<MentoringMember> findAllByMentoring(Mentoring mentoring);
}
