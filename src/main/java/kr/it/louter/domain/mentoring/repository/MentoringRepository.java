package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.Mentoring;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MentoringRepository extends JpaRepository<Mentoring, Long> {

}
