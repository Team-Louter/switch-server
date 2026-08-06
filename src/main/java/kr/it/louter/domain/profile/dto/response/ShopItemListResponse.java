package kr.it.louter.domain.profile.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ShopItemListResponse {
    private List<ShopItemResponse> items;
}
