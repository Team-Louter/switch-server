package kr.it.louter.domain.comment.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.profile.dto.response.EquippedItemsResponse;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.function.Function;

@Getter
@Builder
public class CommentResponse {
    @NotNull
    private Long commentId;

    @NotNull
    private Long userId;

    @NotBlank
    private String userName;

    @NotNull
    private String userProfileImageUrl;

    @NotBlank
    private String content;

    @NotNull
    private Integer depth;

    @NotNull
    private LocalDateTime createdAt;

    @NotNull
    private Boolean isAnonymous;

    @NotNull
    private Boolean deleted;

    @NotNull
    private Integer replyCount;

    private EquippedItemsResponse equippedItems;

    public static CommentResponse from(Comment comment) {
        return from(comment, 0, Function.identity());
    }

    public static CommentResponse from(Comment comment, int replyCount) {
        return from(comment, replyCount, Function.identity());
    }

    public static CommentResponse from(
            Comment comment,
            int replyCount,
            Function<String, String> fileUrlResolver
    ) {
        return from(comment, replyCount, null, fileUrlResolver);
    }

    public static CommentResponse from(
            Comment comment,
            int replyCount,
            ProfileUserEquipped equippedItems,
            Function<String, String> fileUrlResolver
    ) {
        boolean isAnonymous = Boolean.TRUE.equals(comment.getIsAnonymous());
        String displayName = isAnonymous
                ? comment.getAnonymousName()
                : comment.getUser().getUserName();

        String displayProfile = isAnonymous
                ? "profiles/anonymous.png"
                : comment.getUser().getProfileImageUrl();

        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .userId(comment.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(fileUrlResolver.apply(displayProfile))
                .content(comment.isDeleted() ? "삭제된 댓글입니다." : comment.getContent())
                .depth(comment.getDepth())
                .createdAt(comment.getCreatedAt())
                .isAnonymous(comment.getIsAnonymous())
                .deleted(comment.isDeleted())
                .replyCount(replyCount)
                .equippedItems(isAnonymous || equippedItems == null
                        ? null
                        : EquippedItemsResponse.from(equippedItems, fileUrlResolver))
                .build();
    }
}
