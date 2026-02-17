package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringFile;
import kr.it.louter.domain.mentoring.entity.Target;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public interface MentoringFileRepository extends JpaRepository<MentoringFile, Long> {
    List<MentoringFile> findAllByTargetTypeAndTargetId(Target targetType, Long targetId);

    void deleteAllByTargetTypeAndTargetId(Target targetType, Long targetId);
}
