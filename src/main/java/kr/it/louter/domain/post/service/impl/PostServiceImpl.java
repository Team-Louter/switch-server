package kr.it.louter.domain.post.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.PostResponse;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostFile;
import kr.it.louter.domain.post.entity.PostTag;
import kr.it.louter.domain.post.exception.InvalidPostTagException;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import kr.it.louter.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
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
                .anonymousName(
                        request.getIsAnonymous()
                                ? randomNickname(currentUser)
                                : null)
                .build();

        List<PostFile> postFiles = request.getFiles() == null
                ?List.of()
                :request.getFiles().stream()
                        .map(f -> PostFile.builder()
                                .fileUrl(f.getFileUrl())
                                .fileName(f.getFileName())
                                .fileType(f.getFileType())
                                .size(f.getFileSize())
                                .post(post)
                                .build())
                                .toList();
        post.setFiles(postFiles);
        postRepository.save(post);
        return PostResponse.from(post);
    }

    // 게시글 전체 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getAllPosts(Pageable pageable) {
        return postRepository.findAll(pageable)
                .map(PostResponse::from);
    }

    // 카테고리 별 게시글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsByCategory(PostCategory postCategory, Pageable pageable) {
        return postRepository.findByPostCategory(postCategory,pageable)
                .map(PostResponse::from);
    }

    // 말머리 별 게시글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsByCategoryAndTag(PostCategory postCategory, PostTag postTag, Pageable pageable) {
        if (!postCategory.allowTag()) {
            throw new InvalidPostTagException("해당 카테고리에서는 말머리를 사용할 수 없습니다.");
        }
        return postRepository.findByPostCategoryAndPostTag(postCategory, postTag, pageable)
                .map(PostResponse::from);
    }

    // 특정 유저가 작성한 글 조회
    @Override
    @Transactional(readOnly = true)
    public Page<PostResponse> getPostsByUserId(Long userId, Pageable pageable) {
        return postRepository.findByUser_UserId(userId, pageable)
                .map(PostResponse::from);
    }

    // 하나의 게시글 상세 조회
    @Override
    public PostResponse getPost(Long postId) {
        Post post = postRepository.findByPostId(postId)
                .orElseThrow(() -> new PostNotFoundException("해당 게시글을 찾을 수 없습니다."));
        post.increaseViewers();
        return PostResponse.from(post);
    }

}
