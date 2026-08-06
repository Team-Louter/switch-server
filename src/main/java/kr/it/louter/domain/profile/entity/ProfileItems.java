package kr.it.louter.domain.profile.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "profile_items")
public class ProfileItems {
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

    // 배지 혹은 테두리 이미지
    @Column(name = "value_image_url", length = 2048)
    private String valueImageUrl;

    // 칭호
    @Column(name = "value_text", length = 100)
    private String valueText;

    @Column(name = "item_price", nullable = false)
    private Integer itemPrice;

    // 해금 조건
    @Enumerated(EnumType.STRING)
    @Column(name = "unlock_condition", nullable = false)
    private UnlockConditions unlockConditions;
}
