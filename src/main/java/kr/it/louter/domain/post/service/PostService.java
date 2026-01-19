package kr.it.louter.domain.post.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {
    String randomNickname(User user);

    PostResponse createPost(PostRequest request);

    Page<PostResponse> getAllPosts(Pageable pageable);
}
