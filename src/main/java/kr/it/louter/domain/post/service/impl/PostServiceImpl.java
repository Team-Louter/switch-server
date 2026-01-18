package kr.it.louter.domain.post.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.PostResponse;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.InvalidPostTagException;
import kr.it.louter.domain.post.repository.PostRepository;
import kr.it.louter.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public PostResponse createPost(PostRequest request) {
        User currentUser = authService.getCurrentUser();
        // 말머리 없는 카테고리
        if (request.getCategory().allowTag() && request.getTag() != null) {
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
                .files(request.getFiles())
                .build();
        postRepository.save(post);
        return PostResponse.from(post);
    }
}
