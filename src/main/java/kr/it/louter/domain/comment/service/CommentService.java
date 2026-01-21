package kr.it.louter.domain.comment.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.comment.dto.request.CommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentResponse;

public interface CommentService {
    String randomNickname(User user);

    // 댓글 생성
    CommentResponse createComment(Long postId, CommentRequest request);
}
