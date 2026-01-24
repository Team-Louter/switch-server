package kr.it.louter.domain.profile.controller;

import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import kr.it.louter.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/me")
public class MyActivityController {
    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;
    private final HeartService heartService;

    @GetMapping("/posts")
    public Page<MyPostResponse> getMyPosts(
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authService.getCurrentUser().getUserId();
        return postService.getMyPosts(userId,pageable);
    }

    @GetMapping("/comments")
    public Page<MyCommentResponse> getMyComments(
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authService.getCurrentUser().getUserId();
        return commentService.getMyComments(userId, pageable);
    }

    @GetMapping("/hearts")
    public Page<MyPostResponse> getMyLikedPosts(
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authService.getCurrentUser().getUserId();
        return heartService.getMyLikedPosts(userId,pageable);
    }

    @GetMapping("/hearts/received")
    public long getMyReceivedLikeCount() {
        return heartService.getMyReceivedLikeCount();
    }
}
