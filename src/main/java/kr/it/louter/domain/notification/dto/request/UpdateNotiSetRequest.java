package kr.it.louter.domain.notification.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateNotiSetRequest {
    @NotNull
    private Boolean mentoringEnabled;

    @NotNull
    private Boolean commentEnabled;

    @NotNull
    private Boolean scheduleEnabled;
}
