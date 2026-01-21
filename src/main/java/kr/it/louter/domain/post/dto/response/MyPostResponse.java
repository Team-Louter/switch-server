package kr.it.louter.domain.post.dto.response;

import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MyPostResponse {
    private Long postId;
    private String postTitle;
    private PostCategory postCategory;
    private Integer viewers;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime createdAt;

    public static MyPostResponse from(Post post, int likeCount, int commentCount) {
        return MyPostResponse.builder()
                .postId(post.getPostId())
                .postTitle(post.getPostTitle())
                .postCategory(post.getPostCategory())
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .commentCount(commentCount)
                .createdAt(post.getCreatedAt())
                .build();
    }
}
