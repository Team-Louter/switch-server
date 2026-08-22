package kr.it.louter.domain.post.dto.response;

import kr.it.louter.domain.post.entity.Post;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostStatsResponse {
    private Integer viewers;
    private Integer likeCount;

    public static PostStatsResponse from(Post post, int likeCount) {
        return PostStatsResponse.builder()
                .viewers(post.getViewers())
                .likeCount(likeCount)
                .build();
    }
}
