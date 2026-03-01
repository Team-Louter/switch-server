package kr.it.louter.domain.comment.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.request.CommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentResponse;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.entity.AnonymousCommentMapping;
import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.comment.exception.CommentNotFoundException;
import kr.it.louter.domain.comment.exception.CommentNotInPostException;
import kr.it.louter.domain.comment.exception.InvalidCommentException;
import kr.it.louter.domain.comment.repository.AnonymousCommentMappingRepository;
import kr.it.louter.domain.comment.repository.CommentRepository;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.repository.HeartRepository;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.ForbiddenAccessException;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final HeartRepository heartRepository;
    private final AuthService authService;
    private final AnonymousCommentMappingRepository anonymousCommentMappingRepository;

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

    // 특정 게시글에서 유저의 댓글 익명 닉네임 가져오기 (없으면 새로 생성)
    @Override
    @Transactional
    public String getOrCreateAnonymousCommentNickname(Post post, User user) {
        Optional<AnonymousCommentMapping> existingMapping =
                anonymousCommentMappingRepository
                        .findByPost_PostIdAndUser_UserId(post.getPostId(), user.getUserId());

        if (existingMapping.isPresent()) {
            return existingMapping.get().getAnonymousNickname();
        }

        String nickname;
        if (post.getUser().getUserId().equals(user.getUserId())
                && post.getIsAnonymous()
                && post.getAnonymousName() != null) {
            nickname = post.getAnonymousName();
        } else {
            nickname = randomNickname(user);
        }

        AnonymousCommentMapping mapping = AnonymousCommentMapping.builder()
                .post(post)
                .user(user)
                .anonymousNickname(nickname)
                .build();
        anonymousCommentMappingRepository.save(mapping);

        return nickname;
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
                                ? getOrCreateAnonymousCommentNickname(post, currentUser)
                                : null)
                .build();

        commentRepository.save(comment);
        return CommentResponse.from(comment, commentRepository.countByParent_CommentId(comment.getCommentId()));
    }

    // 루트 댓글만 조회
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getRootComment(Long postId) {
        return commentRepository.findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(postId)
                .stream()
                .map(comment -> CommentResponse.from(
                        comment,
                        commentRepository.countByParent_CommentId(comment.getCommentId())
                ))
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
                .map(comment -> CommentResponse.from(
                        comment,
                        commentRepository.countByParent_CommentId(comment.getCommentId())
                ))
                .toList();
    }

    // 특정 유저가 작성한 댓글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<MyCommentResponse> getMyComments(Long userId, Pageable pageable) {
        return commentRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable)
                .map(comment -> {
                    Post post = comment.getPost();
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    return MyCommentResponse.from(comment, likeCount, commentCount);
                });
    }

    // 특정 유저가 작성한 게시글 개수 조회
    @Override
    @Transactional(readOnly = true)
    public long countMyComments(Long userId) {
        return commentRepository.countByUser_UserId(userId);
    }

    // 댓글 수정
    @Override
    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, CommentRequest request) {
        User currentUser = authService.getCurrentUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException("해당 댓글을 찾을 수 없습니다."));

        if (!comment.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("본인 댓글만 수정할 수 있습니다.");
        }

        if (comment.isDeleted()) {
            throw new InvalidCommentException("삭제된 댓글은 수정할 수 없습니다.");
        }
        comment.setContent(request.getContent());
        comment.setIsAnonymous(request.getIsAnonymous());

        if (request.getIsAnonymous()) {
            comment.setAnonymousName(getOrCreateAnonymousCommentNickname(post, currentUser));
        } else {
            comment.setAnonymousName(null);
        }
        comment.setUpdatedAt(LocalDateTime.now());

        return CommentResponse.from(comment, commentRepository.countByParent_CommentId(comment.getCommentId()));
    }

    // 댓글 삭제
    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        User currentUser = authService.getCurrentUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException("해당 댓글을 찾을 수 없습니다."));

        if (!comment.getUser().getUserId().equals(currentUser.getUserId()) &&
                !(currentUser.getRole() == Role.LEADER || currentUser.getRole() == Role.MENTOR)) {
            throw new ForbiddenAccessException("현재 권한으로는 본인 게시글만 삭제할 수 있습니다.");
        }

        if (comment.isDeleted()) {
            throw new InvalidCommentException("이미 삭제된 댓글 입니다.");
        }

        Comment parent = comment.getParent();
        // 단말 노드일 때
        if (comment.getChildren().isEmpty()) {
            commentRepository.delete(comment);

            // 부모가 이미 삭제된 상태일 때, 모든 자식이 삭제되면 전체 삭제
            if (parent != null && parent.isDeleted()) {
                long remainChildren =
                        commentRepository.countByParent_CommentId(parent.getCommentId());

                if (remainChildren == 0) {
                    commentRepository.delete(parent);
                }
            }
            return;
        }
        // 비단말 노드
        comment.setDeleted(true);
        comment.setContent("삭제된 댓글입니다.");


    }
}
