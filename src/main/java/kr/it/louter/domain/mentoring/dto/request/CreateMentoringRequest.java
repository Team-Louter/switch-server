package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.auth.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class CreateMentoringRequest {
    @NotBlank
    private String mentoringName;

    @NotNull
    private Role role;

    private List<Long> mentorIds = new ArrayList<>();
    private List<Long> menteeIds = new ArrayList<>();
}
