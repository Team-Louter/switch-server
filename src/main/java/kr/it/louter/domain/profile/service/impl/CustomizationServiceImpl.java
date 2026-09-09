package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.profile.dto.request.EquipItemRequest;
import kr.it.louter.domain.profile.dto.response.ProfileItemCardResponse;
import kr.it.louter.domain.profile.dto.response.CustomizePageResponse;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ItemAcquisitionType;
import kr.it.louter.domain.profile.entity.ProfileItem;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.exception.ItemNotFoundException;
import kr.it.louter.domain.profile.exception.ItemNotOwnedException;
import kr.it.louter.domain.profile.exception.ItemTypeMismatchException;
import kr.it.louter.domain.profile.exception.ProfileUserEquippedNotFoundException;
import kr.it.louter.domain.profile.repository.ProfileItemRepository;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.domain.profile.repository.ProfileUserInventoryRepository;
import kr.it.louter.domain.profile.service.CheckUnlockConditions;
import kr.it.louter.domain.profile.service.CustomizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomizationServiceImpl implements CustomizationService {

    private final AuthService authService;
    private final ProfileItemRepository profileItemRepository;
    private final ProfileUserInventoryRepository profileUserInventoryRepository;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final CheckUnlockConditions checkUnlockConditions;
    private final FileService fileService;

    @Override
    @Transactional(readOnly = true)
    public CustomizePageResponse getCustomizePage() {
        User currentUser = authService.getCurrentUser();
        Long userId = currentUser.getUserId();

        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId)
                .orElseThrow(() ->
                    new ProfileUserEquippedNotFoundException("장착 정보를 찾을 수 없습니다")
                );

        List<ProfileItem> allItems = profileItemRepository.findAll();

        Set<Long> ownedItemIds = profileUserInventoryRepository.findItemIdsByUserId(userId)
                .stream().collect(Collectors.toSet());

        int userPoint = currentUser.getUserPoint();

        List<ProfileItem> ownedItems = profileItemRepository.findAllById(ownedItemIds);

        List<ProfileItemCardResponse> ownedItemCards = ownedItems.stream()
                .map(item -> ProfileItemCardResponse.from(item, fileService::resolveFileUrl))
                .toList();

        List<ProfileItemCardResponse> purchasableItemCards = allItems.stream()
                .filter(item -> !ownedItemIds.contains(item.getItemId()))
                .filter(item -> item.getAcquisitionType() == ItemAcquisitionType.PURCHASABLE)
                .filter(item -> checkUnlockConditions.isUnlocked(item.getUnlockConditions()))
                .filter(item -> item.getItemPrice() <= userPoint)
                .map(item -> ProfileItemCardResponse.from(item, fileService::resolveFileUrl))
                .collect(Collectors.toList());

        return CustomizePageResponse.builder()
                .equippedItems(EquippedItemsResponse.from(equipped, fileService::resolveFileUrl))
                .ownedItems(ownedItemCards)
                .purchasableItems(purchasableItemCards)
                .build();
    }

    @Override
    @Transactional
    public EquippedItemsResponse updateEquippedItem(EquipItemRequest request) {
        User user = authService.getCurrentUser();
        Long userId = user.getUserId();

        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileUserEquippedNotFoundException("장착 정보를 찾을 수 없습니다"));

        ProfileItem item = null;
        if (request.getItemId() != null) {
            item = profileItemRepository.findById(request.getItemId())
                    .orElseThrow(() -> new ItemNotFoundException("아이템을 찾을 수 없습니다"));

            if (item.getItemType() != request.getItemType()) {
                throw new ItemTypeMismatchException("아이템 타입이 일치하지 않습니다");
            }

            if (!profileUserInventoryRepository.existsByUserIdAndItemId(userId, request.getItemId())) {
                throw new ItemNotOwnedException("보유하지 않은 아이템입니다");
            }
        }

        switch (request.getItemType()) {
            case BORDER -> equipped.setEquippedBorder(item);
            case NAME_COLOR -> equipped.setEquippedNameColor(item);
            case TITLE -> equipped.setEquippedTitle(item);
        }

        profileUserEquippedRepository.save(equipped);
        return EquippedItemsResponse.from(equipped, fileService::resolveFileUrl);
    }
}
