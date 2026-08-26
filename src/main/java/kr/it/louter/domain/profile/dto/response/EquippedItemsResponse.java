package kr.it.louter.domain.profile.dto.response;

import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

@Getter
@Builder
public class EquippedItemsResponse {
    private EquippedItemResponse nameColor;
    private EquippedItemResponse border;
    private EquippedItemResponse title;

    public static EquippedItemsResponse from(ProfileUserEquipped equipped) {
        return from(equipped, Function.identity());
    }

    public static EquippedItemsResponse from(ProfileUserEquipped equipped,
                                             Function<String, String> fileUrlResolver) {
        return EquippedItemsResponse.builder()
                .nameColor(EquippedItemResponse.from(equipped.getEquippedNameColor(), fileUrlResolver))
                .border(EquippedItemResponse.from(equipped.getEquippedBorder(), fileUrlResolver))
                .title(EquippedItemResponse.from(equipped.getEquippedTitle(), fileUrlResolver))
                .build();
    }
}
