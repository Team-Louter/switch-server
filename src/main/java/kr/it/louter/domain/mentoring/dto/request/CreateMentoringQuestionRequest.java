package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import kr.it.louter.domain.mentoring.entity.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMentoringQuestionRequest {
    @NotBlank
    private Status status;

    @NotBlank
    private String title;

    @NotBlank
    private String content;
}
