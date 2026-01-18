package kr.it.louter.domain.post.service;

import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.PostResponse;

public interface PostService {
    PostResponse createPost(PostRequest request);
}
