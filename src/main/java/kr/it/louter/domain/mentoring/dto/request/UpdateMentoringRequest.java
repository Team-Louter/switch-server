package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMentoringRequest {
    @NotBlank
    private String mentoringName;
}
