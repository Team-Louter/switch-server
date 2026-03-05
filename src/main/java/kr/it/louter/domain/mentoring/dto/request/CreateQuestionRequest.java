package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateQuestionRequest {
    @NotNull
    private Long mentoringId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private List<MentoringFileRequest> files;
}
