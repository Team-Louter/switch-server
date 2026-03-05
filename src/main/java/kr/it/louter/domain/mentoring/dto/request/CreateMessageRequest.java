package kr.it.louter.domain.mentoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateMessageRequest {
    @NotNull
    private Long questionId;

    @NotBlank
    private String content;

    private List<MentoringFileRequest> files;
}
