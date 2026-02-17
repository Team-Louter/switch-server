package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentoringFileRepository extends JpaRepository<MentoringFile, Long> {
}
