package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquippedItemsResponse {
    private EquippedItemResponse nameColor;
    private EquippedItemResponse border;
    private EquippedItemResponse title;


    public static EquippedItemsResponse from(ProfileUserEquipped equipped) {
        return EquippedItemsResponse.builder()
                .nameColor(EquippedItemResponse.from(equipped.getEquippedNameColor()))
                .border(EquippedItemResponse.from(equipped.getEquippedBorder()))
                .title(EquippedItemResponse.from(equipped.getEquippedTitle()))
                .build();
    }
}
