package kr.it.louter.domain.post.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostRequest {
    @NotBlank
    private String title;

    @NotBlank
    @Size(max = 20_000)
    private String content;

    @NotNull
    private Boolean isAnonymous;

    @NotNull
    @Schema(example = "INFORMATION")
    private PostCategory category;

    @Schema(example = "INFO_BACKEND")
    private PostTag tag;

    private List<PostFileRequest> files;
}
