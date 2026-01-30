package kr.it.louter.domain.post.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import kr.it.louter.domain.post.dto.response.PostResponse;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PostService {
    String randomNickname(User user);

    PostResponse createPost(PostRequest request);

    Page<PostResponse> getAllPosts(Pageable pageable);

    // 카테고리 별 게시글 조회
    Page<PostResponse> getPostsByCategory(PostCategory postCategory, Pageable pageable);

    // 말머리 별 게시글 조회
    Page<PostResponse> getPostsByCategoryAndTag(PostCategory postCategory, PostTag postTag, Pageable pageable);

    // 특정 유저가 작성한 글 조회
    Page<MyPostResponse> getMyPosts(Long userId, Pageable pageable);

    // 하나의 게시글 상세 조회
    PostResponse getPost(Long postId);

    // 게시글 검색
    Page<PostResponse> searchPostsByKeyword(String keyword, Pageable pageable);

    // 인기글 조회
    List<PostResponse> getPopularPosts();

    // 특정 유저가 작성한 게시글 개수 조회
    long countMyPosts(Long userId);

    // 게시글 수정
    PostResponse updatePost(Long postId, PostRequest request);

    // 게시글 삭제
    void deletePost(Long postId);

    // 고정
    void setPin(Long postId, boolean pinned);
}
