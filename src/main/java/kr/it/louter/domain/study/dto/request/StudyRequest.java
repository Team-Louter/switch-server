package kr.it.louter.domain.study.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudyRequest {
    @NotNull
    private Integer year;

    @NotNull
    private Integer month;

    @NotNull
    private Integer weekNumber;

    @NotBlank
    private String title;

    private String ownContent;

    private String clubContent;
}
