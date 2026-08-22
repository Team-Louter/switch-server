package kr.it.louter.domain.comment.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.comment.dto.request.CreateCommentRequest;
import kr.it.louter.domain.comment.dto.request.UpdateCommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentReplyCountResponse;
import kr.it.louter.domain.comment.dto.response.CommentResponse;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentService {
    // 특정 게시글에서 유저의 댓글 익명 닉네임 가져오기 (없으면 새로 생성)
    String getOrCreateAnonymousCommentNickname(Post post, User user);

    // 댓글 생성
    CommentResponse createComment(Long postId, CreateCommentRequest request);

    // 부모 댓글만 조회
    List<CommentResponse> getRootComment(Long postId);

    // 대댓글 조회
    List<CommentResponse> getReplies(Long postId, Long parentId);

    // 특정 유저가 작성한 댓글 조회
    Page<MyCommentResponse> getMyComments(Long userId, Pageable pageable);

    // 특정 유저가 작성한 게시글 개수 조회
    long countMyComments(Long userId);

    CommentReplyCountResponse getTotalReplyCount(Long postId, Long commentId);

    // 댓글 수정
    CommentResponse updateComment(Long postId, Long commentId, UpdateCommentRequest request);

    // 댓글 삭제
    void deleteComment(Long postId, Long commentId);
}
