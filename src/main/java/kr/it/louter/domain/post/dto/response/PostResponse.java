package kr.it.louter.domain.post.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class PostResponse {
    @NotNull
    private Long postId;

    @NotNull
    private Long userId;

    @NotNull
    private String userName;

    @NotNull
    private String userProfileImageUrl;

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

    @NotNull
    private Integer likeCount;

    @NotNull
    private Integer commentCount;

    @NotNull
    private Boolean isHearted;

    @NotNull
    private Boolean pinned;

    private PostTag tag;
    private List<PostFileResponse> files;

    public static PostResponse from(Post post, int likeCount, int commentCount, Boolean isHearted) {
        List<PostFileResponse> files = post.getFiles()
                .stream()
                .map(PostFileResponse::from)
                .toList();

        String displayName = post.getIsAnonymous()
                ? post.getAnonymousName()
                : post.getUser().getUserName();

        String displayProfile = post.getIsAnonymous()
                ? "https://api.louter.site/files/download/df3a71b5-70cf-4ddf-b561-35a2404a4ad0.png"
                : post.getUser().getProfileImageUrl();

        return PostResponse.builder()
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(displayProfile)
                .postTitle(post.getPostTitle())
                .postContent(post.getPostContent())
                .category(post.getPostCategory())
                .createdAt(post.getCreatedAt())
                .isAnonymous(post.getIsAnonymous())
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .commentCount(commentCount)
                .isHearted(isHearted)
                .pinned(post.getPinned())
                .tag(post.getPostTag())
                .files(files)
                .build();
    }
}
