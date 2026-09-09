package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.NameColor;
import kr.it.louter.domain.profile.entity.ProfileItem;
import kr.it.louter.domain.profile.entity.embedded.UnlockCondition;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class ShopItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private NameColor valueColor;
    private Integer itemPrice;
    private boolean isOwned;
    private boolean isEquipped;
    private boolean isPurchasable;
    private List<UnlockCondition> unlockConditions;


    public static ShopItemResponse from(ProfileItem item, boolean isOwned, boolean isEquipped, boolean isPurchasable) {
        return from(item, isOwned, isEquipped, isPurchasable, Function.identity());
    }

    public static ShopItemResponse from(ProfileItem item, boolean isOwned, boolean isEquipped,
                                        boolean isPurchasable, Function<String, String> fileUrlResolver) {
        return ShopItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(fileUrlResolver.apply(item.getThumbnailUrl()))
                .valueColor(item.getValueColor())
                .itemPrice(item.getItemPrice())
                .isOwned(isOwned)
                .isEquipped(isEquipped)
                .isPurchasable(isPurchasable)
                .unlockConditions(item.getUnlockConditions())
                .build();
    }
}
