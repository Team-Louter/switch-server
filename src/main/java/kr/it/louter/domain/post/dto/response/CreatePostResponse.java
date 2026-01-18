package kr.it.louter.domain.post.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class CreatePostResponse {
    @NotNull
    private Long postId;

    @NotNull
    private String userName;

    @NotBlank
    private String postTitle;

    @NotBlank
    private String postContent;

    @NotNull
    private PostCategory category;

    @NotNull
    private LocalDateTime createdAt;

    @NotNull
    private Boolean isAnonymous;

    @NotNull
    private Integer viewers;

    private PostTag tag;
    private List<PostFileResponse> files;

    public static CreatePostResponse from(Post post) {
        List<PostFileResponse> files = post.getFiles()
                .stream()
                .map(PostFileResponse::from)
                .toList();

        return CreatePostResponse.builder()
                .postId(post.getPostId())
                .userName(post.getUser().getUserName())
                .postTitle(post.getPostTitle())
                .postContent(post.getPostContent())
                .category(post.getPostCategory())
                .createdAt(post.getCreatedAt())
                .isAnonymous(post.getIsAnonymous())
                .viewers(post.getViewers())
                .tag(post.getPostTag())
                .files(files)
                .build();
    }
}
