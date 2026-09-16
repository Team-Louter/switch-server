package kr.it.louter.domain.comment.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.request.CreateCommentRequest;
import kr.it.louter.domain.comment.dto.request.UpdateCommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentReplyCountResponse;
import kr.it.louter.domain.comment.dto.response.CommentResponse;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.entity.Comment;
import kr.it.louter.domain.comment.exception.CommentNotFoundException;
import kr.it.louter.domain.comment.exception.CommentNotInPostException;
import kr.it.louter.domain.comment.exception.InvalidCommentException;
import kr.it.louter.domain.comment.repository.CommentRepository;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.heart.repository.HeartRepository;
import kr.it.louter.domain.nickname.service.NicknameService;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.entity.NotificationTargetType;
import kr.it.louter.domain.notification.service.NotiDispatchService;
import kr.it.louter.domain.notification.service.NotificationContext;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.ForbiddenAccessException;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final HeartRepository heartRepository;
    private final AuthService authService;
    private final NicknameService nicknameService;
    private final NotiDispatchService notiDispatchService;
    private final FileService fileService;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final PointService pointService;

    @Override
    @Transactional
    public String getOrCreateAnonymousCommentNickname(Post post, User user) {
        return nicknameService.getOrCreateNickname(user, post);
    }


    // 댓글 생성
    @Override
    @Transactional
    public CommentResponse createComment(Long postId, CreateCommentRequest request) {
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
        pointService.grantPoint(currentUser.getUserId(), PointType.COMMENT_CREATED, comment.getCommentId());

        User receiver = parent != null ? parent.getUser() : post.getUser();

        if (receiver != null && !receiver.getUserId().equals(currentUser.getUserId())) {
            NotificationContext notificationContext = Boolean.TRUE.equals(comment.getIsAnonymous())
                    ? NotificationContext.anonymous(
                            comment.getAnonymousName(),
                            NotificationTargetType.COMMENT,
                            comment.getCommentId(),
                            post.getPostId()
                    )
                    : NotificationContext.actor(
                            currentUser,
                            NotificationTargetType.COMMENT,
                            comment.getCommentId(),
                            post.getPostId()
                    );

            notiDispatchService.send(
                    receiver,
                    NotiType.COMMENT,
                    "새 댓글이 달렸습니다",
                    comment.getContent(),
                    notificationContext
            );
        }
        return CommentResponse.from(
                comment,
                commentRepository.countByParent_CommentId(comment.getCommentId()),
                findEquippedItems(comment),
                fileService::resolveFileUrl
        );
    }

    // 루트 댓글만 조회
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getRootComment(Long postId) {
        List<Comment> comments = commentRepository.findByPost_PostIdAndParentIsNullOrderByCreatedAtAsc(postId);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByCommentAuthors(comments);

        return comments.stream()
                .map(comment -> CommentResponse.from(
                        comment,
                        commentRepository.countByParent_CommentId(comment.getCommentId()),
                        equippedItemsByUserId.get(comment.getUser().getUserId()),
                        fileService::resolveFileUrl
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
        List<Comment> comments = commentRepository.findByParent_CommentIdOrderByCreatedAtAsc(parentId);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByCommentAuthors(comments);

        return comments.stream()
                .map(comment -> CommentResponse.from(
                        comment,
                        commentRepository.countByParent_CommentId(comment.getCommentId()),
                        equippedItemsByUserId.get(comment.getUser().getUserId()),
                        fileService::resolveFileUrl
                ))
                .toList();
    }

    // 특정 유저가 작성한 댓글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<MyCommentResponse> getMyComments(Long userId, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Comment> comments = commentRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(comments.getContent());

        return comments
                .map(comment -> {
                    Post post = comment.getPost();
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return MyCommentResponse.from(
                            comment,
                            likeCount,
                            commentCount,
                            isHearted,
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                });
    }

    // 특정 유저가 작성한 게시글 개수 조회
    @Override
    @Transactional(readOnly = true)
    public long countMyComments(Long userId) {
        return commentRepository.countByUser_UserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public CommentReplyCountResponse getTotalReplyCount(Long postId, Long commentId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException("해당 댓글을 찾을 수 없습니다."));

        if (!comment.getPost().getPostId().equals(postId)) {
            throw new CommentNotInPostException("해당 게시글의 댓글이 아닙니다.");
        }

        long count = commentRepository.countAllDescendants(postId, commentId);

        return CommentReplyCountResponse.from(comment, count);
    }

    // 댓글 수정
    @Override
    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, UpdateCommentRequest request) {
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

        return CommentResponse.from(
                comment,
                commentRepository.countByParent_CommentId(comment.getCommentId()),
                findEquippedItems(comment),
                fileService::resolveFileUrl
        );
    }

    private Map<Long, ProfileUserEquipped> findEquippedItemsByCommentAuthors(List<Comment> comments) {
        List<Long> userIds = comments.stream()
                .filter(comment -> !Boolean.TRUE.equals(comment.getIsAnonymous()))
                .map(comment -> comment.getUser().getUserId())
                .distinct()
                .toList();

        if (userIds.isEmpty()) {
            return Map.of();
        }

        return profileUserEquippedRepository.findAllByUserIds(userIds).stream()
                .collect(Collectors.toMap(ProfileUserEquipped::getUserId, equipped -> equipped));
    }

    private Map<Long, ProfileUserEquipped> findEquippedItemsByPostAuthors(List<Comment> comments) {
        List<Long> userIds = comments.stream()
                .map(Comment::getPost)
                .filter(post -> !Boolean.TRUE.equals(post.getIsAnonymous()))
                .map(post -> post.getUser().getUserId())
                .distinct()
                .toList();

        if (userIds.isEmpty()) {
            return Map.of();
        }

        return profileUserEquippedRepository.findAllByUserIds(userIds).stream()
                .collect(Collectors.toMap(ProfileUserEquipped::getUserId, equipped -> equipped));
    }

    private ProfileUserEquipped findEquippedItems(Comment comment) {
        if (Boolean.TRUE.equals(comment.getIsAnonymous())) {
            return null;
        }
        return profileUserEquippedRepository.findByUserId(comment.getUser().getUserId())
                .orElse(null);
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

        boolean isOwner = comment.getUser() != null
                && comment.getUser().getUserId().equals(currentUser.getUserId());
        boolean isAdmin = currentUser.getRole() == Role.LEADER
                || currentUser.getRole() == Role.MENTOR;

        if (!isOwner && !isAdmin) {
            throw new ForbiddenAccessException("현재 권한으로는 본인 게시글만 삭제할 수 있습니다.");
        }

        if (comment.isDeleted()) {
            throw new InvalidCommentException("이미 삭제된 댓글 입니다.");
        }

        Comment parent = comment.getParent();
        // 단말 노드일 때
        if (comment.getChildren().isEmpty()) {
            commentRepository.delete(comment);
            commentRepository.flush();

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
        comment.softDelete();
    }
}
