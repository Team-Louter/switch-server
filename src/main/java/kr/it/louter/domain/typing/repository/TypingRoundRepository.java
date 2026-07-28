package kr.it.louter.domain.typing.repository;

import kr.it.louter.domain.typing.entity.TypingRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TypingRoundRepository extends JpaRepository<TypingRound, Long> {
}
