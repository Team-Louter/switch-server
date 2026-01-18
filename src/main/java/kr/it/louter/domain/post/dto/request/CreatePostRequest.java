package kr.it.louter.domain.post.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class CreatePostRequest {
    @NotNull
    private String userName;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    @NotNull
    private Boolean isAnonymous;

    @NotNull
    private PostCategory category;

    private PostTag tag;
    private List<MultipartFile> files;
}
