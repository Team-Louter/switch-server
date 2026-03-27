package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudyRequest {
    @NotNull
    private Integer month;

    @NotNull
    private Integer weekNumber;

    @NotBlank
    private String title;

    @NotBlank
    private String ownContent;

    @NotBlank
    private String clubContent;
}
