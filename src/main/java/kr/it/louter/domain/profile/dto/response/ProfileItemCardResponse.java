package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItem;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProfileItemCardResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private Integer itemPrice;

    public static ProfileItemCardResponse from(ProfileItem item) {
        return ProfileItemCardResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(item.getThumbnailUrl())
                .itemPrice(item.getItemPrice())
                .build();
    }
}
