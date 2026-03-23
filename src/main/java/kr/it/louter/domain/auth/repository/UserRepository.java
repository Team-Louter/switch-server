package kr.it.louter.domain.auth.repository;

import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 유저 조회
    Optional<User> findByUserId(Long userId);
    Optional<User> findByUserEmail(String email);
    Optional<User> findByUserNameAndStudentId(String userName, Integer studentId);

    // 유저 존재 확인
    boolean existsByUserId(Long userId);
    boolean existsByUserEmailAndUserProvider(String userEmail, Provider provider);

    // 기수로 조회
    List<User> findAllByGenerationIn(List<Integer> generations);

    // 전공 함께 조회
    @Query("""
    select u from User u
    left join fetch u.majors
    where u.userId = :userId
    """)
    Optional<User> findByIdWithMajors(Long userId);

}
