package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquippedItemsResponse {
    private EquippedItemResponse nameColor;
    private EquippedItemResponse border;
    private EquippedItemResponse badge;
    private EquippedItemResponse title;

    // 장착 정보가 없거나 일부 슬롯이 비어 있어도 안전하게 응답을 만든다.
    public static EquippedItemsResponse from(ProfileUserEquipped equipped) {
        if (equipped == null) {
            return EquippedItemsResponse.builder().build();
        }
        return EquippedItemsResponse.builder()
                .nameColor(EquippedItemResponse.from(equipped.getEquippedNameColor()))
                .border(EquippedItemResponse.from(equipped.getEquippedBorder()))
                .badge(EquippedItemResponse.from(equipped.getEquippedBadge()))
                .title(EquippedItemResponse.from(equipped.getEquippedTitle()))
                .build();
    }
}
