package kr.it.louter.domain.profile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CustomizePageResponse {
    private EquippedItemsResponse equippedItems;
    private List<ProfileItemCardResponse> ownedItems;
    private List<ProfileItemCardResponse> purchasableItems;

}
