package kr.it.louter.domain.profile.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MyPageResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private String profileImageUrl;

    private long postCount;
    private long commentCount;
    private long likePostCount;
    private long receivedLikeCount;
}
