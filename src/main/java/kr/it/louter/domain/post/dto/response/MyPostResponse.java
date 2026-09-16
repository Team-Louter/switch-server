package kr.it.louter.domain.post.dto.response;

import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.function.Function;

@Getter
@Builder
public class MyPostResponse {
    private Long postId;
    private Long userId;
    private String userName;
    private String userProfileImageUrl;
    private Boolean isAnonymous;
    private String postTitle;
    private PostCategory postCategory;
    private Integer viewers;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean isHearted;
    private LocalDateTime createdAt;
    private EquippedItemsResponse equippedItems;

    public static MyPostResponse from(Post post, int likeCount, int commentCount, boolean isHearted) {
        return from(post, likeCount, commentCount, isHearted, null, Function.identity());
    }

    public static MyPostResponse from(
            Post post,
            int likeCount,
            int commentCount,
            boolean isHearted,
            ProfileUserEquipped equippedItems,
            Function<String, String> fileUrlResolver
    ) {
        boolean isAnonymous = Boolean.TRUE.equals(post.getIsAnonymous());
        String displayName = isAnonymous
                ? post.getAnonymousName()
                : post.getUser().getUserName();
        String displayProfile = isAnonymous
                ? "profiles/anonymous.png"
                : post.getUser().getProfileImageUrl();

        return MyPostResponse.builder()
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(fileUrlResolver.apply(displayProfile))
                .isAnonymous(post.getIsAnonymous())
                .postTitle(post.getPostTitle())
                .postCategory(post.getPostCategory())
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .commentCount(commentCount)
                .isHearted(isHearted)
                .createdAt(post.getCreatedAt())
                .equippedItems(isAnonymous || equippedItems == null
                        ? null
                        : EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
