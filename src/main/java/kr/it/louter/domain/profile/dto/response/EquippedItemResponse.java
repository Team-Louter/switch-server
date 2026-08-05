package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItems;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquippedItemResponse {
    private Long itemId;
    private ItemType itemType;
    private String itemName;
    private String valueColor;
    private String valueImageUrl;
    private String valueText;

    // 장착 아이템의 표시 정보를 응답 형태로 변환한다.
    public static EquippedItemResponse from(ProfileItems item) {
        if (item == null) {
            return null;
        }
        return EquippedItemResponse.builder()
                .itemId(item.getItemId())
                .itemType(item.getItemType())
                .itemName(item.getItemName())
                .valueColor(item.getValueColor())
                .valueImageUrl(item.getValueImageUrl())
                .valueText(item.getValueText())
                .build();
    }
}
