package kr.it.louter.domain.comment.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.it.louter.domain.comment.entity.Comment;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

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

    public static CommentResponse from(Comment comment) {
        return from(comment, 0);
    }

    public static CommentResponse from(Comment comment, int replyCount) {
        String displayName = comment.getIsAnonymous()
                ? comment.getAnonymousName()
                : comment.getUser().getUserName();

        String displayProfile = comment.getIsAnonymous()
                ? "https://api.louter.site/files/download/13693bd1-8eb0-4b74-a0cc-eb6d3d55d65a.png"
                : comment.getUser().getProfileImageUrl();

        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .userId(comment.getUser().getUserId())
                .userName(displayName)
                .userProfileImageUrl(displayProfile)
                .content(comment.isDeleted() ? "삭제된 댓글입니다." : comment.getContent())
                .depth(comment.getDepth())
                .createdAt(comment.getCreatedAt())
                .isAnonymous(comment.getIsAnonymous())
                .deleted(comment.isDeleted())
                .replyCount(replyCount)
                .build();
    }
}
