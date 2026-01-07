package kr.it.louter.domain.auth.repository;

import kr.it.louter.domain.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.security.Provider;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // 유저 조회
    Optional<User> findByUserId(Long userId);
    Optional<User> findByUserEmail(String email);

    // 유저 존재 확인
    boolean existByUserId(Long userId);
    boolean existByUserEmailAndUserProvider(Long userId, Provider provider);
}
