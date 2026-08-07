package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItems;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CustomizableItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private Integer itemPrice;

    public static CustomizableItemResponse from(ProfileItems item) {
        return CustomizableItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(item.getThumbnailUrl())
                .itemPrice(item.getItemPrice())
                .build();
    }
}
