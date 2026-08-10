package kr.it.louter.domain.typing.repository;

import kr.it.louter.domain.typing.entity.TypingResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypingResultRepository extends JpaRepository<TypingResult, Long> {
}
