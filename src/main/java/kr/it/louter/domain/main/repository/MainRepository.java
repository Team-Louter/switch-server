package kr.it.louter.domain.main.repository;

import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MainRepository extends JpaRepository<User, Long> {
    @Query("""
    select u from User u
    left join fetch u.majors
    where (:generation is null or u.generation = :generation)
    order by
        u.generation asc,
        case
            when u.role = 'LEADER' then 1
            when u.role = 'MENTOR' then 2
            when u.role = 'MENTEE' then 3
            else 4
        end,
        u.hakbun asc
    """)
    List<User> findMembersOrderByGenerationAndRoleAndHakbun(
            @Param("generation") Integer generation
    );
}
