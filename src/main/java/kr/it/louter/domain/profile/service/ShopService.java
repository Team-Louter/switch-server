package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.dto.response.ProfileItemResponse;
import kr.it.louter.domain.profile.dto.response.ShopItemListResponse;
import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItems;

public interface ShopService {
    ShopItemListResponse getShopItems(ItemType type);
    ProfileItemResponse purchaseItem(ItemType itemType, Long itemId);
}
