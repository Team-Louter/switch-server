package kr.it.louter.domain.profile.repository;

import kr.it.louter.domain.profile.entity.ProfileItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileItemRepository extends JpaRepository<ProfileItem, Long> {
}
