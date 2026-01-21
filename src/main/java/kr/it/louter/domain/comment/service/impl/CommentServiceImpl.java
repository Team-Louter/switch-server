package kr.it.louter.domain.comment.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.request.CommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentResponse;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.comment.exception.CommentNotFoundException;
import kr.it.louter.domain.comment.exception.CommentNotInPostException;
import kr.it.louter.domain.comment.repository.CommentRepository;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AuthService authService;

    @Override
    public String randomNickname(User user) {
        List<String> nicknames = user.getNicknames();
        if (nicknames.isEmpty()) {
            return "익명";
        }
        return nicknames.get(
                (int) (Math.random() * nicknames.size())
        );
    }

    // 댓글 생성
    @Override
    @Transactional
    public CommentResponse createComment(Long postId, CommentRequest request) {
        User currentUser = authService.getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));

        Comment parent = null;
        int depth = 0;
        if(request.getParentId() != null) {
            parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new CommentNotFoundException("부모 댓글을 찾을 수 없습니다."));
            depth = parent.getDepth() + 1;
        }

        Comment comment = Comment.builder()
                .user(currentUser)
                .post(post)
                .content(request.getContent())
                .isAnonymous(request.getIsAnonymous())
                .parent(parent)
                .depth(depth)
                .anonymousName(
                        request.getIsAnonymous()
                                ? randomNickname(currentUser)
                                : null)
                .build();

        commentRepository.save(comment);
        return CommentResponse.from(comment);
    }

    // 루트 댓글만 조회
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getRootComment(Long postId) {
        return commentRepository.findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(postId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }

    // 대댓글 조회
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getReplies(Long postId, Long parentId) {
        Comment parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new CommentNotFoundException("부모 댓글을 찾을 수 없습니다."));
        if (!parent.getPost().getPostId().equals(postId)) {
            throw new CommentNotInPostException("해당 게시글의 댓글이 아닙니다.");
        }
        return commentRepository.findByParent_CommentIdOrderByCreatedAtAsc(parentId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }

    // 특정 유저가 작성한 댓글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<MyCommentResponse> getMyComments(Long userId, Pageable pageable) {
        return commentRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable)
                .map(comment -> {
                    Post post = comment.getPost();
                    int likeCount = 0; // 좋아요 기능 만들고 수정 예정
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    return MyCommentResponse.from(comment, likeCount, commentCount);
                });
    }
}
