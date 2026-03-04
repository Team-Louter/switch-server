package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateStudyRequest {
    @NotNull
    private Integer month;

    @NotNull
    private Integer weekNumber;

    @NotBlank
    private String title;

    @NotBlank
    private String content;
}
