package kr.it.louter.domain.profile.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.profile.entity.embedded.UnlockCondition;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "profile_item")
public class ProfileItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    private ItemType itemType;

    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Column(name = "thumbnail_url", length = 2048)
    private String thumbnailUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "value_color")
    private NameColor valueColor;

    @Column(name = "value_image_url", length = 2048)
    private String valueImageUrl;

    @Column(name = "value_text", length = 100)
    private String valueText;

    @Column(name = "item_price", nullable = false)
    private Integer itemPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "acquisition_type", nullable = false)
    @Builder.Default
    private ItemAcquisitionType acquisitionType = ItemAcquisitionType.PURCHASABLE;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "profile_item_unlock_condition",
            joinColumns = @JoinColumn(name = "item_id")
    )
    @Builder.Default
    private List<UnlockCondition> unlockConditions = new ArrayList<>();
}
