package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.profile.dto.response.ProfileItemResponse;
import kr.it.louter.domain.profile.dto.response.ShopItemListResponse;
import kr.it.louter.domain.profile.dto.response.ShopItemResponse;
import kr.it.louter.domain.profile.entity.ItemAcquisitionType;
import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItem;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.entity.ProfileUserInventory;
import kr.it.louter.domain.profile.exception.*;
import kr.it.louter.domain.profile.repository.ProfileItemRepository;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.domain.profile.repository.ProfileUserInventoryRepository;
import kr.it.louter.domain.profile.service.CheckUnlockConditions;
import kr.it.louter.domain.profile.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final ProfileItemRepository profileItemRepository;
    private final ProfileUserInventoryRepository profileUserInventoryRepository;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final AuthService authService;
    private final CheckUnlockConditions checkUnlockConditions;
    private final FileService fileService;
    private final PointService pointService;

    @Override
    @Transactional(readOnly = true)
    public ShopItemListResponse getShopItems(ItemType type) {
        List<ProfileItem> items = profileItemRepository.findAll();

        if (type != null) {
            items = items.stream()
                    .filter(item -> item.getItemType() == type)
                    .toList();
        }

        User user = authService.getCurrentUser();
        Long userId = user.getUserId();

        Set<Long> ownedItemIds = new HashSet<>(
                profileUserInventoryRepository.findItemIdsByUserId(userId));

        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId).orElse(null);
        Set<Long> equippedItemIds = collectEquippedItemIds(equipped);

        int userPoint = user.getUserPoint();

        List<ShopItemResponse> itemResponses = items.stream()
                .map(item -> ShopItemResponse.from(
                        item,
                        ownedItemIds.contains(item.getItemId()),
                        equippedItemIds.contains(item.getItemId()),
                        isPurchasable(item, ownedItemIds.contains(item.getItemId()), userPoint),
                        fileService::resolveFileUrl
                ))
                .toList();

        return ShopItemListResponse.builder()
                .items(itemResponses)
                .build();
    }

    private Set<Long> collectEquippedItemIds(ProfileUserEquipped equipped) {
        if (equipped == null) {
            return Set.of();
        }

        Set<Long> ids = new HashSet<>();
        if (equipped.getEquippedBorder() != null) {
            ids.add(equipped.getEquippedBorder().getItemId());
        }
        if (equipped.getEquippedNameColor() != null) {
            ids.add(equipped.getEquippedNameColor().getItemId());
        }
        if (equipped.getEquippedTitle() != null) {
            ids.add(equipped.getEquippedTitle().getItemId());
        }
        return ids;
    }
    
    private boolean isPurchasable(ProfileItem item, boolean isOwned, int userPoint) {
        if (isOwned) {
            return false;
        }
        if (item.getAcquisitionType() == ItemAcquisitionType.ASSIGNED_ONLY) {
            return false;
        }
        if (!checkUnlockConditions.isUnlocked(item.getUnlockConditions())) {
            return false;
        }
        return item.getItemPrice() <= userPoint;
    }

    @Override
    @Transactional
    public ProfileItemResponse purchaseItem(ItemType itemType, Long itemId) {
        User user = authService.getCurrentUser();

        ProfileItem item = profileItemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException("해당 아이템을 찾을 수 없습니다"));

        if (item.getItemType() != itemType) {
            throw new ItemTypeMismatchException("아이템 타입이 일치하지 않습니다");
        }

        if (item.getAcquisitionType() == ItemAcquisitionType.ASSIGNED_ONLY) {
            throw new ItemNotPurchasableException("직접 지급 전용 아이템은 구매할 수 없습니다");
        }

        if (profileUserInventoryRepository.existsByUserIdAndItemId(user.getUserId(), itemId)) {
            throw new AlreadyOwnedItemException("이미 보유한 아이템입니다");
        }

        if (!checkUnlockConditions.isUnlocked( item.getUnlockConditions()) ) {
            throw new UnlockConditionNotMetException("해금 조건을 충족하지 않았습니다");
        }

        boolean spent = item.getItemPrice() == 0 || pointService.spendPoint(
                user.getUserId(),
                item.getItemPrice(),
                PointType.ITEM_PURCHASE,
                item.getItemId(),
                item.getItemName()
        );

        if (!spent) {
            throw new LackOfPointException("포인트가 부족합니다");
        }

        ProfileUserInventory inventory = ProfileUserInventory.builder()
                .user(user)
                .item(item)
                .build();
        profileUserInventoryRepository.save(inventory);

        ProfileItemResponse itemResponse = ProfileItemResponse.from(item, fileService::resolveFileUrl);

        return itemResponse;
    }
}
