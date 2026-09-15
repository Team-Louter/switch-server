package kr.it.louter.domain.post.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostFile;
import kr.it.louter.domain.post.entity.PostTag;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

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
    private EquippedItemsResponse equippedItems;

    public static PostResponse from(Post post, int likeCount, int commentCount, Boolean isHearted) {
        return from(post, likeCount, commentCount, isHearted, post.getFiles(), null, Function.identity());
    }

    public static PostResponse from(Post post, int likeCount, int commentCount, Boolean isHearted, List<PostFile> postFiles) {
        return from(post, likeCount, commentCount, isHearted, postFiles, null, Function.identity());
    }

    public static PostResponse from(
            Post post,
            int likeCount,
            int commentCount,
            Boolean isHearted,
            Function<String, String> fileUrlResolver
    ) {
        return from(post, likeCount, commentCount, isHearted, post.getFiles(), null, fileUrlResolver);
    }

    public static PostResponse from(Post post, int likeCount, int commentCount, Boolean isHearted,
                                    List<PostFile> postFiles, Function<String, String> fileUrlResolver
    ) {
        return from(post, likeCount, commentCount, isHearted, postFiles, null, fileUrlResolver);
    }

    public static PostResponse from(Post post, int likeCount, int commentCount, Boolean isHearted,
                                    List<PostFile> postFiles, ProfileUserEquipped equippedItems,
                                    Function<String, String> fileUrlResolver
    ) {
        List<PostFileResponse> files = postFiles.stream()
                .map(file -> PostFileResponse.from(file, fileUrlResolver))
                .toList();

        boolean isAnonymous = Boolean.TRUE.equals(post.getIsAnonymous());
        String displayName = isAnonymous
                ? post.getAnonymousName()
                : post.getUser().getUserName();

        String displayProfile = isAnonymous
                ? "profiles/anonymous.png"
                : post.getUser().getProfileImageUrl();

        return PostResponse.builder()
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(fileUrlResolver.apply(displayProfile))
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
                .equippedItems(isAnonymous || equippedItems == null
                        ? null
                        : EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
