package kr.it.louter.domain.profile.dto.request;

import kr.it.louter.domain.profile.entity.ItemType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipItemRequest {
    private ItemType itemType;
    private Long itemId;
}
