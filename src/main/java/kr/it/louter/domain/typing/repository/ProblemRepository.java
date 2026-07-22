package kr.it.louter.domain.typing.repository;

import kr.it.louter.domain.typing.entity.TypingProblem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<TypingProblem, Long> {
}
