package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.profile.dto.response.CustomizableItemResponse;
import kr.it.louter.domain.profile.dto.response.CustomizePageResponse;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ProfileItems;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.entity.UnlockConditions;
import kr.it.louter.domain.profile.repository.ProfileItemRepository;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import kr.it.louter.domain.profile.repository.ProfileUserInventoryRepository;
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

    @Override
    @Transactional
    public CustomizePageResponse getCustomizePage() {
        User currentUser = authService.getCurrentUser();
        Long userId = currentUser.getUserId();

        ProfileUserEquipped equipped = profileUserEquippedRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ProfileUserEquipped newEquipped = ProfileUserEquipped.builder()
                            .user(currentUser)
                            .build();
                    return profileUserEquippedRepository.save(newEquipped);
                });

        List<ProfileItems> allItems = profileItemRepository.findAll();

        Set<Long> ownedItemIds = profileUserInventoryRepository.findItemIdsByUserId(userId)
                .stream().collect(Collectors.toSet());

        int userPoint = currentUser.getUserPoint();

        List<CustomizableItemResponse> purchasableItems = allItems.stream()
                .filter(item -> !ownedItemIds.contains(item.getItemId()))
                .filter(item -> item.getUnlockConditions() == UnlockConditions.NONE)
                .filter(item -> item.getItemPrice() <= userPoint)
                .map(CustomizableItemResponse::from)
                .collect(Collectors.toList());

        return CustomizePageResponse.builder()
                .equippedItems(EquippedItemsResponse.from(equipped))
                .purchasableItems(purchasableItems)
                .build();
    }
}
