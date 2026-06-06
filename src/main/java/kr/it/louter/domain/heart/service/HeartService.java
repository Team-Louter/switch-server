package kr.it.louter.domain.heart.service;

import kr.it.louter.domain.heart.dto.HeartUserResponse;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface HeartService {
    // 하트 토글
    boolean likeOrUnlikePost(Long postId);

    // 특정 유저가 좋아요 누른 게시글 조회
    Page<MyPostResponse> getMyLikedPosts(Long userId, Pageable pageable);

    // 특정 유저가 작성한 모든 게시물이 받은 좋아요 수 조회
    long getMyReceivedLikeCount();

    // 특정 유저가 누른 좋아요 개수 조회
    long countMyHearts(Long userId);

    // 특정 게시글 좋아요 누른 사람 조회
    @Transactional
    List<HeartUserResponse> getLikedUsers(Long postId);
}
