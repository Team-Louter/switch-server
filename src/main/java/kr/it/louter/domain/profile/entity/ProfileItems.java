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

    @Column(name = "thumbnail_url", nullable = false, length = 2048)
    private String thumbnailUrl;

    @Column(name = "value_color", length = 20)
    private String valueColor;

    @Column(name = "value_image_url", length = 2048)
    private String valueImageUrl;

    @Column(name = "value_text", length = 100)
    private String valueText;

    @Column(name = "item_price", nullable = false)
    private Integer itemPrice;
}
