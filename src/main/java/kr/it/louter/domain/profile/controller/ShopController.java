package kr.it.louter.domain.profile.controller;

import kr.it.louter.domain.profile.dto.response.ShopItemListResponse;
import kr.it.louter.domain.profile.entity.ItemType;
import kr.it.louter.domain.profile.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @GetMapping("/items")
    public ShopItemListResponse getShopItems(
            @RequestParam(required = false) ItemType type) {
        return shopService.getShopItems(type);
    }

    @PostMapping("/{itemType}/{itemId}")
    public ResponseEntity<String> purchaseItem(
            @PathVariable ItemType itemType,
            @PathVariable Long itemId) {
        shopService.purchaseItem(itemType, itemId);
        return ResponseEntity.ok("구매 완료");
    }
}
