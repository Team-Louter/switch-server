package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class UpdateMentoringRequest {
    @NotBlank
    private String mentoringName;

    private List<Long> memberIds = new ArrayList<>();
}
