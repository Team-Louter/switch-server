package kr.it.louter.domain.comment.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.comment.dto.request.CommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {
    String randomNickname(User user);

    // 댓글 생성
    CommentResponse createComment(Long postId, CommentRequest request);

    // 부모 댓글만 조회
    List<CommentResponse> getRootComment(Long postId);

    // 대댓글 조회
    List<CommentResponse> getReplies(Long postId, Long parentId);
}
