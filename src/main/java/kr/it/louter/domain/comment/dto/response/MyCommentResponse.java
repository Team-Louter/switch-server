package kr.it.louter.domain.comment.dto.response;

import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MyCommentResponse {
    private Long commentId;
    private String commentContent;
    private LocalDateTime commentCreatedAt;

    private Long postId;
    private String postTitle;
    private PostCategory postCategory;
    private Integer viewers;
    private Integer likeCount;
    private Boolean isHearted;
    private Integer commentCount;

    public static MyCommentResponse from(Comment comment, int likeCount, int commentCount, boolean isHearted) {
        Post post = comment.getPost();
        return MyCommentResponse.builder()
                .commentId(comment.getCommentId())
                .commentContent(comment.isDeleted() ? "삭제된 댓글입니다." : comment.getContent())
                .commentCreatedAt(comment.getCreatedAt())
                .postId(post.getPostId())
                .postTitle(post.getPostTitle())
                .postCategory(post.getPostCategory())
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .isHearted(isHearted)
                .commentCount(commentCount)
                .build();
    }
}
