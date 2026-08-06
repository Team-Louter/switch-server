package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItems;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ShopItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private Integer itemPrice;
    private boolean isOwned;
    private boolean isEquipped;
    private boolean isPurchasable;

    public static ShopItemResponse from(ProfileItems item, boolean isOwned, boolean isEquipped, boolean isPurchasable) {
        return ShopItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(item.getThumbnailUrl())
                .itemPrice(item.getItemPrice())
                .isOwned(isOwned)
                .isEquipped(isEquipped)
                .isPurchasable(isPurchasable)
                .build();
    }
}
