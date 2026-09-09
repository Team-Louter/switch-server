package kr.it.louter.domain.admin.repository;

import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminRepository extends JpaRepository<User, Long> {
    @Query("""
        select u from User u
        where u.role != Role.STUDENT
          and (:keyword is null
            or u.userName like concat('%', :keyword, '%')
            or cast(u.studentId as string) like concat('%', :keyword, '%'))
        order by
            u.generation asc,
            case
                when u.role = Role.LEADER then 1
                when u.role = Role.MENTOR then 2
                when u.role = Role.MENTEE then 3
                else 4
            end,
            u.studentId asc
    """)
    List<User> searchMembers(@Param("keyword") String keyword);
}
