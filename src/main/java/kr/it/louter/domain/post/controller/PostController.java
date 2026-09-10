package kr.it.louter.domain.post.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import kr.it.louter.domain.post.dto.request.PostRequest;
import kr.it.louter.domain.post.dto.response.PostResponse;
import kr.it.louter.domain.post.dto.response.PostStatsResponse;
import kr.it.louter.domain.post.entity.PostCategory;
import kr.it.louter.domain.post.entity.PostTag;
import kr.it.louter.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    @PostMapping
    public PostResponse createPost(@Valid @RequestBody PostRequest request) {
        return postService.createPost(request);
    }

    @GetMapping
    public Page<PostResponse> getAllPosts(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return postService.getAllPosts(pageable);
    }

    @GetMapping("/category/{category}")
    public Page<PostResponse> getPostsByCategory(
            @PathVariable PostCategory category,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
            ) {
        return postService.getPostsByCategory(category,pageable);
    }

    @GetMapping("/category/{category}/tag/{tag}")
    public Page<PostResponse> getPostsByCategoryAndTag(
            @PathVariable PostCategory category,
            @PathVariable PostTag tag,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return postService.getPostsByCategoryAndTag(category,tag,pageable);
    }

    @GetMapping("/{postId}")
    public PostResponse getPost(@PathVariable Long postId) {
        return postService.getPost(postId);
    }

    @GetMapping("/{postId}/stats")
    public PostStatsResponse getPostStats(@PathVariable Long postId) {
        return postService.getPostStats(postId);
    }

    @GetMapping("/search")
    public Page<PostResponse> searchPosts(
            @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return postService.searchPostsByKeyword(keyword, pageable);
    }

    @GetMapping("/hot")
    public List<PostResponse> getHotPosts() {
        return postService.getPopularPosts();
    }

    @PutMapping("/{postId}")
    public PostResponse updatePost(@PathVariable Long postId, @Valid @RequestBody PostRequest request) {
        return postService.updatePost(postId, request);
    }

    @DeleteMapping("/{postId}")
    public void deletePost(@PathVariable Long postId) {
        postService.deletePost(postId);
    }

    @PutMapping("/{postId}/pin")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "게시글 고정 상태 변경 성공")})
    public ResponseEntity<Void> pinPost(@PathVariable Long postId, @RequestParam boolean pinned) {
        postService.setPin(postId, pinned);
        return ResponseEntity.noContent().build();
    }
}
