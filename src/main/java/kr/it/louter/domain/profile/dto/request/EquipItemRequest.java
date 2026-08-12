package kr.it.louter.domain.profile.dto.request;

import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.profile.entity.ItemType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipItemRequest {
    @NotNull
    private ItemType itemType;

    private Long itemId;
}
