package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.auth.entity.Role;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class CreateMentoringRequest {
    @NotBlank
    private String mentoringName;

    @NotNull
    private Role role;
}
