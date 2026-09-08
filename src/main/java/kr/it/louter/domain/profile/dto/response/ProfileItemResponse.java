package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.NameColor;
import kr.it.louter.domain.profile.entity.ProfileItem;
import kr.it.louter.domain.profile.entity.embedded.UnlockCondition;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProfileItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private NameColor valueColor;
    private String valueImageUrl;
    private String valueText;
    private Integer itemPrice;
    private List<UnlockCondition> unlockConditions;

    public static ProfileItemResponse from(ProfileItem item) {
        return ProfileItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(item.getThumbnailUrl())
                .valueColor(item.getValueColor())
                .valueImageUrl(item.getValueImageUrl())
                .valueText(item.getValueText())
                .itemPrice(item.getItemPrice())
                .unlockConditions(item.getUnlockConditions())
                .build();

    }

}
