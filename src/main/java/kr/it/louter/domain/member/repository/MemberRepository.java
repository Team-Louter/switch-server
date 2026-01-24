package kr.it.louter.domain.member.repository;

import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MemberRepository extends JpaRepository<User, Long> {
    @Query("""
        select u from User u
        where (:keyword is null
            or u.userName like concat('%', :keyword, '%')
            or cast(u.hakbun as string) like concat('%', :keyword, '%'))
    """)
    List<User> search(@Param("keyword") String keyword);
}
