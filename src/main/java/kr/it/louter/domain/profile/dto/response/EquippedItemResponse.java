package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.NameColor;
import kr.it.louter.domain.profile.entity.ProfileItem;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

@Getter
@Builder
public class EquippedItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private NameColor valueColor;
    private String valueImageUrl;
    private String valueText;

    public static EquippedItemResponse from(ProfileItem item) {
        return from(item, Function.identity());
    }

    public static EquippedItemResponse from(ProfileItem item, Function<String, String> fileUrlResolver) {
        if (item == null) {
            return null;
        }
        return EquippedItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .valueColor(item.getValueColor())
                .valueImageUrl(fileUrlResolver.apply(item.getValueImageUrl()))
                .valueText(item.getValueText())
                .build();
    }
}
