package kr.it.louter.domain.member.repository;

import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemberRepository extends JpaRepository<User, Long> {
    @Query("""
    select u from User u
    left join fetch u.majors
    where u.role != kr.it.louter.domain.auth.entity.Role.STUDENT
      and (:generation is null or u.generation = :generation)
      and (:keyword is null
        or u.userName like concat('%', :keyword, '%')
        or cast(u.studentId as string) like concat('%', :keyword, '%'))
    order by
        u.generation asc,
        case
            when u.role = 'LEADER' then 1
            when u.role = 'MENTOR' then 2
            when u.role = 'MENTEE' then 3
            else 4
        end,
        u.studentId asc
""")
    List<User> findMembers(
            @Param("generation") Integer generation,
            @Param("keyword") String keyword
    );
}
