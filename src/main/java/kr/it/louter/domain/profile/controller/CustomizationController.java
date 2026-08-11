package kr.it.louter.domain.profile.controller;

import kr.it.louter.domain.profile.dto.request.EquipItemRequest;
import kr.it.louter.domain.profile.dto.response.CustomizePageResponse;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import jakarta.validation.Valid;
import kr.it.louter.domain.profile.service.CustomizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/profile")
public class CustomizationController {

    private final CustomizationService customizationService;

    @GetMapping("/customize")
    public CustomizePageResponse getProfileCustomizationPage() {
        return customizationService.getCustomizePage();
    }

    @PatchMapping("/equip")
    public EquippedItemsResponse updateEquippedItem(@RequestBody @Valid EquipItemRequest request) {
        return customizationService.updateEquippedItem(request);
    }

}
