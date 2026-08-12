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

    // 아이템 이미지
    @Column(name = "thumbnail_url", nullable = false, length = 2048)
    private String thumbnailUrl;

    // 이름색상
    @Column(name = "value_color", length = 20)
    private String valueColor;

    // 테두리 이미지
    @Column(name = "value_image_url", length = 2048)
    @Builder.Default
    private String valueImageUrl = "https://api.louter.site/files/download/67f96f60-ba6e-4e5a-add0-e117e6e56f9f.png";

    // 칭호
    @Column(name = "value_text", length = 100)
    private String valueText;

    @Column(name = "item_price", nullable = false)
    private Integer itemPrice;

    // 해금 조건
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "profile_item_unlock_condition",
            joinColumns = @JoinColumn(name = "item_id")
    )
    @Builder.Default
    private List<UnlockCondition> unlockConditions = new ArrayList<>();
}
