package kr.it.louter.domain.profile.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "profile_user_equipped")
public class ProfileUserEquipped {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipped_border_id")
    private ProfileItems equippedBorder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipped_name_color_id")
    private ProfileItems equippedNameColor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipped_badge_id")
    private ProfileItems equippedBadge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipped_title_id")
    private ProfileItems equippedTitle;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
