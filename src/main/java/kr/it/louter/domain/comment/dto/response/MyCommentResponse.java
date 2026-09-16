package kr.it.louter.domain.comment.dto.response;

import kr.it.louter.domain.comment.entity.Comment;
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
public class MyCommentResponse {
    private Long commentId;
    private String commentContent;
    private LocalDateTime commentCreatedAt;

    private Long postId;
    private Long userId;
    private String userName;
    private String userProfileImageUrl;
    private Boolean isAnonymous;
    private String postTitle;
    private PostCategory postCategory;
    private Integer viewers;
    private Integer likeCount;
    private Boolean isHearted;
    private Integer commentCount;
    private EquippedItemsResponse equippedItems;

    public static MyCommentResponse from(Comment comment, int likeCount, int commentCount, boolean isHearted) {
        return from(comment, likeCount, commentCount, isHearted, null, Function.identity());
    }

    public static MyCommentResponse from(
            Comment comment,
            int likeCount,
            int commentCount,
            boolean isHearted,
            ProfileUserEquipped equippedItems,
            Function<String, String> fileUrlResolver
    ) {
        Post post = comment.getPost();
        boolean isAnonymous = Boolean.TRUE.equals(post.getIsAnonymous());
        String displayName = isAnonymous
                ? post.getAnonymousName()
                : post.getUser().getUserName();
        String displayProfile = isAnonymous
                ? "profiles/anonymous.png"
                : post.getUser().getProfileImageUrl();

        return MyCommentResponse.builder()
                .commentId(comment.getCommentId())
                .commentContent(comment.isDeleted() ? "삭제된 댓글입니다." : comment.getContent())
                .commentCreatedAt(comment.getCreatedAt())
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(fileUrlResolver.apply(displayProfile))
                .isAnonymous(post.getIsAnonymous())
                .postTitle(post.getPostTitle())
                .postCategory(post.getPostCategory())
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .isHearted(isHearted)
                .commentCount(commentCount)
                .equippedItems(isAnonymous || equippedItems == null
                        ? null
                        : EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
