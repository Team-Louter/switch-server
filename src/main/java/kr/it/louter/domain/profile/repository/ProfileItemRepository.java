package kr.it.louter.domain.profile.repository;

import kr.it.louter.domain.profile.entity.ProfileItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileItemRepository extends JpaRepository<ProfileItems, Long> {
}
