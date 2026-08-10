package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.profile.dto.response.ProfileItemResponse;
import kr.it.louter.domain.profile.dto.response.ShopItemListResponse;
import kr.it.louter.domain.profile.dto.response.ShopItemResponse;
import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.entity.ProfileItems;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.entity.ProfileUserInventory;
import kr.it.louter.domain.profile.entity.UnlockConditions;
import kr.it.louter.domain.profile.repository.ProfileItemRepository;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.domain.profile.repository.ProfileUserInventoryRepository;
import kr.it.louter.domain.profile.service.ShopService;
import kr.it.louter.global.exception.AlreadyOwnedItemException;
import kr.it.louter.global.exception.ItemNotFoundException;
import kr.it.louter.global.exception.ItemTypeMismatchException;
import kr.it.louter.global.exception.LackOfPointException;
import kr.it.louter.global.exception.UnlockConditionNotMetException;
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
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ShopItemListResponse getShopItems(ItemType type) {
        List<ProfileItems> items = profileItemRepository.findAll();

        // type = null -> 전체 조회
        if (type != null) {
            items = items.stream()
                    .filter(item -> item.getItemType() == type)
                    .toList();
        }

        // 유저 및 id 조회
        User user = authService.getCurrentUser();
        Long userId = user.getUserId();

        // 소유중인 아이템 id 세트 만들기
        Set<Long> ownedItemIds = new HashSet<>(
                profileUserInventoryRepository.findItemIdsByUserId(userId));

        // 장착중인 아이템 id 조회
        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId).orElse(null);
        Set<Long> equippedItemIds = collectEquippedItemIds(equipped);

        // 포인트 조회
        int userPoint = user.getUserPoint();

        List<ShopItemResponse> itemResponses = items.stream()
                .map(item -> ShopItemResponse.from(
                        item,
                        ownedItemIds.contains(item.getItemId()),
                        equippedItemIds.contains(item.getItemId()),
                        isPurchasable(item, ownedItemIds.contains(item.getItemId()), userPoint)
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
    
    private boolean isPurchasable(ProfileItems item, boolean isOwned, int userPoint) {
        if (isOwned) {
            return false;
        }
        if (item.getUnlockConditions() != null && item.getUnlockConditions() != UnlockConditions.NONE) {
            return false;
        }
        return item.getItemPrice() <= userPoint;
    }

    @Override
    @Transactional
    public ProfileItemResponse purchaseItem(ItemType itemType, Long itemId) {
        User user = authService.getCurrentUser();

        ProfileItems item = profileItemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException("해당 아이템을 찾을 수 없습니다"));

        if (item.getItemType() != itemType) {
            throw new ItemTypeMismatchException("아이템 타입이 일치하지 않습니다");
        }

        List<Long> ownedItemIds = profileUserInventoryRepository.findItemIdsByUserId(user.getUserId());
        if (ownedItemIds.contains(itemId)) {
            throw new AlreadyOwnedItemException("이미 보유한 아이템입니다");
        }

        if (item.getUnlockConditions() != UnlockConditions.NONE) {
            throw new UnlockConditionNotMetException("해금 조건을 충족하지 않았습니다");
        }

        if (user.getUserPoint() < item.getItemPrice()) {
            throw new LackOfPointException("포인트가 부족합니다");
        }

        user.setUserPoint(user.getUserPoint() - item.getItemPrice());
        userRepository.save(user);

        ProfileUserInventory inventory = ProfileUserInventory.builder()
                .user(user)
                .item(item)
                .build();
        profileUserInventoryRepository.save(inventory);

        ProfileItemResponse itemResponse = ProfileItemResponse.from(item);

        return itemResponse;
    }
}
