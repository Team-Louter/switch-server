package kr.it.louter.domain.comment.dto.response;

import kr.it.louter.domain.comment.entity.Comment;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommentReplyCountResponse {
    private Long commentId;
    private long count;

    public static CommentReplyCountResponse from(Comment comment, long count) {
        return CommentReplyCountResponse.builder()
                .commentId(comment.getCommentId())
                .count(count)
                .build();
    }
}
