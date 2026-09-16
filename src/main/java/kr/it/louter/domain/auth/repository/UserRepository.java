package kr.it.louter.domain.auth.repository;

import jakarta.persistence.LockModeType;
import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
    boolean existsByUserEmail(String userEmail);
    boolean existsByUserEmailAndUserProvider(String userEmail, Provider provider);

    // 기수로 조회
    List<User> findAllByGenerationIn(List<Integer> generations);

    // 역할로 조회
    List<User> findAllByRole(Role role);

    // 전공 함께 조회
    @Query("""
    select u from User u
    left join fetch u.majors
    where u.userId = :userId
    """)
    Optional<User> findByIdWithMajors(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLoginAt = :now WHERE u.userId = :userId")
    void updateLastLoginAt(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.userId = :userId")
    Optional<User> findByIdForPointUpdate(@Param("userId") Long userId);

    List<User> findAllByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(String userEmail, String recoveryEmail);

    boolean existsByUserEmailIgnoreCaseOrRecoveryEmailIgnoreCase(String userEmail, String recoveryEmail);

    List<User> findAllByGoogleSubjectOrRecoveryGoogleSubject(String googleSubject, String recoveryGoogleSubject);
}
