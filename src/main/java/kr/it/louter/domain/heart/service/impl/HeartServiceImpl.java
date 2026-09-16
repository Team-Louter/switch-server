package kr.it.louter.domain.heart.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.repository.CommentRepository;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.heart.dto.HeartUserResponse;
import kr.it.louter.domain.heart.entity.Heart;
import kr.it.louter.domain.heart.repository.HeartRepository;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HeartServiceImpl implements HeartService {
    private final HeartRepository heartRepository;
    private final PostRepository postRepository;
    private final AuthService authService;
    private final CommentRepository commentRepository;
    private final FileService fileService;
    private final PointService pointService;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;

    // 하트 토글
    @Override
    @Transactional
    public boolean likeOrUnlikePost(Long postId) {
        User currentUser = authService.getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("게시글이 존재하지 않습니다."));

        return heartRepository.findByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId())
                .map(heart -> {
                    heartRepository.delete(heart);
                    return false;
                })
                .orElseGet(() -> {
                    heartRepository.save(new Heart(null, LocalDateTime.now(), post, currentUser));
                    pointService.grantPoint(currentUser.getUserId(), PointType.POST_LIKED, post.getPostId());
                    return true;
                });
    }

    // 특정 유저가 좋아요 누른 게시글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<MyPostResponse> getMyLikedPosts(Long userId, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Heart> hearts = heartRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(
                hearts.getContent().stream()
                        .map(Heart::getPost)
                        .toList()
        );

        return hearts
                .map(heart -> {
                    Post post = heart.getPost();
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount =
                            commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return MyPostResponse.from(
                            post,
                            likeCount,
                            commentCount,
                            isHearted,
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                });
    }

    private Map<Long, ProfileUserEquipped> findEquippedItemsByPostAuthors(List<Post> posts) {
        List<Long> userIds = posts.stream()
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

    // 특정 유저가 작성한 모든 게시물이 받은 좋아요 수 조회
    @Override
    @Transactional(readOnly = true)
    public long getMyReceivedLikeCount() {
        User currentUser = authService.getCurrentUser();
        return heartRepository.countByPost_User_UserId(currentUser.getUserId());
    }

    // 특정 유저가 누른 좋아요 개수 조회
    @Override
    @Transactional(readOnly = true)
    public long countMyHearts(Long userId) {
        return heartRepository.countByUser_UserId(userId);
    }

    // 특정 게시글 좋아요 누른 사람 조회
    @Override
    @Transactional(readOnly = true)
    public List<HeartUserResponse> getLikedUsers(Long postId) {
        postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("게시글이 존재하지 않습니다."));
        return heartRepository.findByPost_PostId(postId)
                .stream()
                .map(heart -> HeartUserResponse.from(heart.getUser(), fileService::resolveFileUrl))
                .toList();
    }
}
