package kr.it.louter.domain.post.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.repository.CommentRepository;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.heart.repository.HeartRepository;
import kr.it.louter.domain.nickname.service.NicknameService;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import kr.it.louter.domain.post.dto.response.PostResponse;
import kr.it.louter.domain.post.dto.response.PostStatsResponse;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostFile;
import kr.it.louter.domain.post.entity.PostTag;
import kr.it.louter.domain.post.exception.ForbiddenAccessException;
import kr.it.louter.domain.post.exception.InvalidPostTagException;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostCountProjection;
import kr.it.louter.domain.post.repository.PostFileRepository;
import kr.it.louter.domain.post.repository.PostRepository;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.entity.ProfileUserEquipped;
import kr.it.louter.domain.profile.repository.ProfileUserEquippedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final AuthService authService;
    private final CommentRepository commentRepository;
    private final HeartRepository heartRepository;
    private final PostFileRepository postFileRepository;
    private final NicknameService nicknameService;
    private final FileService fileService;
    private final ProfileUserEquippedRepository profileUserEquippedRepository;
    private final PointService pointService;

    @Override
    @Transactional
    public PostResponse createPost(PostRequest request) {
        User currentUser = authService.getCurrentUser();
        // 말머리 없는 카테고리
        if (!request.getCategory().allowTag() && request.getTag() != null) {
            throw new InvalidPostTagException("해당 카테고리에는 말머리가 들어올 수 없습니다.");
        }

        // 말머리 있는 카테고리
        if (request.getTag() != null && !request.getTag().isValidCategory(request.getCategory())) {
            throw new InvalidPostTagException("해당 카테고리에서 사용가능한 말머리가 아닙니다.");
        }

        Post post = Post.builder()
                .user(currentUser)
                .postTitle(request.getTitle())
                .postContent(request.getContent())
                .isAnonymous(request.getIsAnonymous())
                .postCategory(request.getCategory())
                .postTag(request.getTag())
                .build();

        postRepository.save(post);
        if (request.getIsAnonymous()) {
            String nickname = nicknameService.getOrCreateNickname(currentUser, post);
            post.setAnonymousName(nickname);
        }

        List<PostFile> postFiles = request.getFiles() == null
                ? new ArrayList<>()
                :request.getFiles().stream()
                        .map(f -> PostFile.builder()
                                .fileUrl(fileService.normalizeStorageValue(f.getFileUrl(), "posts"))
                                .fileName(f.getFileName())
                                .fileType(f.getFileType())
                                .size(f.getFileSize())
                                .post(post)
                                .build())
                .collect(Collectors.toCollection(ArrayList::new));
        post.getFiles().addAll(postFiles);
        postRepository.save(post);
        pointService.grantPoint(currentUser.getUserId(), PointType.POST_CREATED, post.getPostId());

        return PostResponse.from(
                post,
                0,
                0,
                false,
                post.getFiles(),
                findEquippedItems(post),
                fileService::resolveFileUrl
        );
    }

    // 게시글 전체 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getAllPosts(Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Post> posts = postRepository.findAllWithUser(pageable);
        List<Long> postIds = posts.getContent().stream()
                .map(Post::getPostId)
                .toList();

        if (postIds.isEmpty()) {
            return posts.map(post -> PostResponse.from(
                    post,
                    0,
                    0,
                    false,
                    List.of(),
                    fileService::resolveFileUrl
            ));
        }

        Map<Long, List<PostFile>> filesByPostId = findFilesByPostId(postIds);
        Map<Long, Integer> likeCounts = toCountMap(heartRepository.findLikeCountsByPostIds(postIds));
        Map<Long, Integer> commentCounts = toCountMap(commentRepository.findCommentCountsByPostIds(postIds));
        Set<Long> heartedPostIds = new HashSet<>(
                heartRepository.findHeartedPostIds(currentUser.getUserId(), postIds)
        );
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts.getContent());

        return posts.map(post -> {
            Long postId = post.getPostId();
            int likeCount = likeCounts.getOrDefault(postId, 0);
            int commentCount = commentCounts.getOrDefault(postId, 0);
            boolean isHearted = heartedPostIds.contains(postId);
            List<PostFile> files = filesByPostId.getOrDefault(postId, List.of());
            return PostResponse.from(
                    post,
                    likeCount,
                    commentCount,
                    isHearted,
                    files,
                    equippedItemsByUserId.get(post.getUser().getUserId()),
                    fileService::resolveFileUrl
            );
        });
    }

    private Map<Long, List<PostFile>> findFilesByPostId(List<Long> postIds) {
        Map<Long, List<PostFile>> filesByPostId = new LinkedHashMap<>();
        postIds.forEach(postId -> filesByPostId.put(postId, new ArrayList<>()));

        postFileRepository.findAllByPostIds(postIds)
                .forEach(postFile -> {
                    Long postId = postFile.getPost().getPostId();
                    filesByPostId.computeIfAbsent(postId, ignored -> new ArrayList<>())
                            .add(postFile);
                });

        return filesByPostId;
    }

    private Map<Long, Integer> toCountMap(List<PostCountProjection> counts) {
        return counts.stream()
                .collect(Collectors.toMap(
                        PostCountProjection::getPostId,
                        count -> count.getTotalCount().intValue()
                ));
    }

    // 카테고리 별 게시글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsByCategory(PostCategory postCategory, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Post> posts = postRepository.findByPostCategory(postCategory, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts.getContent());

        return posts
                .map(post -> {
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return PostResponse.from(
                            post,
                            likeCount,
                            commentCount,
                            isHearted,
                            post.getFiles(),
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                });
    }

    // 말머리 별 게시글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsByCategoryAndTag(PostCategory postCategory, PostTag postTag, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        if (!postCategory.allowTag()) {
            throw new InvalidPostTagException("해당 카테고리에서는 말머리를 사용할 수 없습니다.");
        }
        Page<Post> posts = postRepository.findByPostCategoryAndPostTag(postCategory, postTag, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts.getContent());

        return posts
                .map(post -> {
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return PostResponse.from(
                            post,
                            likeCount,
                            commentCount,
                            isHearted,
                            post.getFiles(),
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                });
    }

    // 특정 유저가 작성한 글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<MyPostResponse> getMyPosts(Long userId, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Post> posts = postRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts.getContent());

        return posts
                .map(post -> {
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

    // 하나의 게시글 상세 조회
    @Override
    @Transactional
    public PostResponse getPost(Long postId) {
        User currentUser = authService.getCurrentUser();
        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));
        int likeCount = heartRepository.countByPost_PostId(postId);
        int commentCount = commentRepository.countByPost_PostId(postId);
        boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), postId);
        postRepository.increaseViewers(postId);
        return PostResponse.from(
                post,
                likeCount,
                commentCount,
                isHearted,
                post.getFiles(),
                findEquippedItems(post),
                fileService::resolveFileUrl
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PostStatsResponse getPostStats(Long postId) {
        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() ->
                        new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));

        int likeCount = heartRepository.countByPost_PostId(postId);

        return PostStatsResponse.from(post, likeCount);
    }

    // 게시글 검색
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> searchPostsByKeyword(String keyword, Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        Page<Post> posts = postRepository.searchByKeyword(keyword, pageable);
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts.getContent());

        return posts
                .map(post -> {
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return PostResponse.from(
                            post,
                            likeCount,
                            commentCount,
                            isHearted,
                            post.getFiles(),
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                });
    }

    // 인기글 조회
    @Override
    @Transactional(readOnly = true)
    public List<PostResponse> getPopularPosts() {
        User currentUser = authService.getCurrentUser();
        LocalDateTime twoWeeksAgo = LocalDateTime.now().minusDays(14);
        List<Post> posts = postRepository.getPopularPosts(twoWeeksAgo, PageRequest.of(0, 3));
        Map<Long, ProfileUserEquipped> equippedItemsByUserId = findEquippedItemsByPostAuthors(posts);

        return posts.stream()
                .map(post -> {
                    int likeCount = heartRepository.countByPost_PostId(post.getPostId());
                    int commentCount = commentRepository.countByPost_PostId(post.getPostId());
                    boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
                    return PostResponse.from(
                            post,
                            likeCount,
                            commentCount,
                            isHearted,
                            post.getFiles(),
                            equippedItemsByUserId.get(post.getUser().getUserId()),
                            fileService::resolveFileUrl
                    );
                })
                .toList();
    }

    // 특정 유저가 작성한 게시글 개수 조회
    @Override
    @Transactional(readOnly = true)
    public long countMyPosts(Long userId) {
        return postRepository.countByUser_UserId(userId);
    }

    // 게시글 수정
    @Override
    @Transactional
    public PostResponse updatePost(Long postId, PostRequest request) {
        User currentUser = authService.getCurrentUser();

        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() -> new PostNotFoundException("해달 게시글을 찾을 수 없습니다."));

        if (!post.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("본인 게시글만 수정할 수 있습니다.");
        }

        // 말머리 없는 카테고리
        if (!request.getCategory().allowTag() && request.getTag() != null) {
            throw new InvalidPostTagException("해당 카테고리에는 말머리가 들어올 수 없습니다.");
        }

        // 말머리 있는 카테고리
        if (request.getTag() != null && !request.getTag().isValidCategory(request.getCategory())) {
            throw new InvalidPostTagException("해당 카테고리에서 사용가능한 말머리가 아닙니다.");
        }

        post.setPostTitle(request.getTitle());
        post.setPostContent(request.getContent());
        post.setPostCategory(request.getCategory());
        post.setPostTag(request.getTag());
        if (request.getIsAnonymous()) {
            if (post.getAnonymousName() == null) {
                post.setAnonymousName(
                        nicknameService.getOrCreateNickname(currentUser, post));
            }
        }
        post.setIsAnonymous(request.getIsAnonymous());

        if (request.getFiles() != null) {
            List<String> oldFileKeys = post.getFiles().stream()
                            .map(PostFile::getFileUrl)
                                    .toList();
            List<PostFile> newFiles = request.getFiles().stream()
                            .map(f -> PostFile.builder()
                                    .fileUrl(fileService.normalizeStorageValue(
                                            f.getFileUrl(), "posts"
                                    ))
                                    .fileName(f.getFileName())
                                    .fileType(f.getFileType())
                                    .size(f.getFileSize())
                                    .post(post)
                                    .build())
                    .toList();

            Set<String> retainedKeys = newFiles.stream()
                            .map(PostFile::getFileUrl)
                            .collect(Collectors.toSet());

            post.getFiles().clear();
            post.getFiles().addAll(newFiles);
            List<String> removedKeys = oldFileKeys.stream()
                    .filter(key -> !retainedKeys.contains(key))
                    .toList();
            fileService.deleteAfterCommit(removedKeys);
        }
        int likeCount = heartRepository.countByPost_PostId(post.getPostId());
        int commentCount = commentRepository.countByPost_PostId(post.getPostId());
        boolean isHearted = heartRepository.existsByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId());
        return PostResponse.from(
                post,
                likeCount,
                commentCount,
                isHearted,
                post.getFiles(),
                findEquippedItems(post),
                fileService::resolveFileUrl
        );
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

    private ProfileUserEquipped findEquippedItems(Post post) {
        if (Boolean.TRUE.equals(post.getIsAnonymous())) {
            return null;
        }
        return profileUserEquippedRepository.findByUserId(post.getUser().getUserId())
                .orElse(null);
    }

    // 게시글 삭제
    @Override
    @Transactional
    public void deletePost(Long postId) {
        User currentUser = authService.getCurrentUser();

        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() -> new PostNotFoundException("해달 게시글을 찾을 수 없습니다."));

        if (!post.getUser().getUserId().equals(currentUser.getUserId()) &&
                !(currentUser.getRole() == Role.LEADER || currentUser.getRole() == Role.MENTOR)) {
            throw new ForbiddenAccessException("현재 권한으로는 본인 게시글만 삭제할 수 있습니다.");
        }

        List<String> fileKeys = post.getFiles().stream()
                        .map(PostFile::getFileUrl)
                                .toList();

        postRepository.delete(post);
        fileService.deleteAfterCommit(fileKeys);
    }

    // 고정
    @Override
    @Transactional
    public void setPin(Long postId, boolean pinned) {
        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));
        post.setPinned(pinned);
    }
}
