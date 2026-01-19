package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStudyRequest {
    @NotBlank
    private Long studyId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;
}
