package kr.it.louter.domain.typing.repository;

import kr.it.louter.domain.typing.entity.TypingProblemType;
import kr.it.louter.domain.typing.entity.TypingProblem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TypingProblemRepository extends JpaRepository<TypingProblem, Long> {
    @Query("""
            select p from TypingProblem p
            where p.problemType = :problemType
            order by function('RAND')
            """)
    List<TypingProblem> findRandomProblems(
            @Param("problemType") TypingProblemType problemType,
            Pageable pageable
    );
}
