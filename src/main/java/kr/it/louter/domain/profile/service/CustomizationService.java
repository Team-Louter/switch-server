package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.dto.request.EquipItemRequest;
import kr.it.louter.domain.profile.dto.response.CustomizePageResponse;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;

public interface CustomizationService {
    CustomizePageResponse getCustomizePage();
    EquippedItemsResponse updateEquippedItem(EquipItemRequest request);
}
