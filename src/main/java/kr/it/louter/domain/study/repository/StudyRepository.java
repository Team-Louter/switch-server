package kr.it.louter.domain.study.repository;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.study.entity.Study;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.jar.JarFile;

public interface StudyRepository extends JpaRepository<Study, Long> {
    List<Study> findByUser(User user);

    Long studyId(Long studyId);
}
