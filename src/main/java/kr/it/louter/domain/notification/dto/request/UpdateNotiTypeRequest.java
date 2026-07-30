package kr.it.louter.domain.notification.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateNotiTypeRequest {
    @NotNull
    private Boolean pushEnabled;

    @NotNull
    private Boolean inAppEnabled;

    @NotNull
    private Boolean emailEnabled;
}
