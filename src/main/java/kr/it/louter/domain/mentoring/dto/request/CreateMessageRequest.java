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

    @NotNull
    private Long userId;

    @NotBlank
    private String content;

    private List<String> fileUrls;
}
