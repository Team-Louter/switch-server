package kr.it.louter.domain.member.dto.request;

import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.auth.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeRoleRequest {
    @NotNull
    private Long userId;

    @NotNull
    private Role role;
}
