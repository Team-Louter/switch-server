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
        return from(item, Function.identity());
    }

    public static ProfileItemResponse from(ProfileItem item, Function<String, String> fileUrlResolver) {
        return ProfileItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .thumbnailUrl(fileUrlResolver.apply(item.getThumbnailUrl()))
                .valueColor(item.getValueColor())
                .valueImageUrl(fileUrlResolver.apply(item.getValueImageUrl()))
                .valueText(item.getValueText())
                .itemPrice(item.getItemPrice())
                .unlockConditions(item.getUnlockConditions())
                .build();

    }

}
