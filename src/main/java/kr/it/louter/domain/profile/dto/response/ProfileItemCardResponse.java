package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.NameColor;
import kr.it.louter.domain.profile.entity.ProfileItem;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

@Getter
@Builder
public class ProfileItemCardResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String thumbnailUrl;
    private Integer itemPrice;
    private NameColor valueColor;

    public static ProfileItemCardResponse from(ProfileItem item) {
        return from(item, Function.identity());
    }

    public static ProfileItemCardResponse from(ProfileItem item, Function<String, String> fileUrlResolver) {
        return ProfileItemCardResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(fileUrlResolver.apply(item.getThumbnailUrl()))
                .itemPrice(item.getItemPrice())
                .valueColor(item.getValueColor())
                .build();
    }
}
