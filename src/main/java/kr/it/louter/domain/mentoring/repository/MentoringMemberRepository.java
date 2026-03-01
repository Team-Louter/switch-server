package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentoringMemberRepository extends JpaRepository<MentoringMember, Long> {
    List<MentoringMember> findAllByUser(User user);
    List<MentoringMember> findAllByMentoringAndRole(Mentoring mentoring, Role role);
    Optional<MentoringMember> findByMentoringAndUser(Mentoring mentoring, User user);
    void deleteByMentoringAndUser_UserId(Mentoring mentoring, Long userId);
    List<MentoringMember> findAllByMentoring(Mentoring mentoring);
}
