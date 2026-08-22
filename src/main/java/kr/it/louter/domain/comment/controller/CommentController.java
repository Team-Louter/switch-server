package kr.it.louter.domain.comment.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.comment.dto.request.CreateCommentRequest;
import kr.it.louter.domain.comment.dto.request.UpdateCommentRequest;
import kr.it.louter.domain.comment.dto.response.CommentReplyCountResponse;
import kr.it.louter.domain.comment.dto.response.CommentResponse;
import kr.it.louter.domain.comment.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    public CommentResponse createComment(
            @PathVariable Long postId, @Valid @RequestBody CreateCommentRequest commentRequest) {
        return commentService.createComment(postId, commentRequest);
    }

    @GetMapping
    public List<CommentResponse> getRootComments(@PathVariable Long postId) {
        return commentService.getRootComment(postId);
    }

    @GetMapping("/{commentId}/replies")
    public List<CommentResponse> getReplies(@PathVariable Long postId, @PathVariable Long commentId) {
        return commentService.getReplies(postId, commentId);
    }

    @GetMapping("/{commentId}/total-reply-count")
    public CommentReplyCountResponse getTotalReplyCount(@PathVariable Long postId, @PathVariable Long commentId) {
        return commentService.getTotalReplyCount(postId, commentId);
    }

    @PutMapping("/{commentId}")
    public CommentResponse updateComment(
            @PathVariable Long postId, @PathVariable Long commentId,
            @Valid @RequestBody UpdateCommentRequest commentRequest) {
        return commentService.updateComment(postId, commentId, commentRequest);
    }

    @DeleteMapping("/{commentId}")
    public void deleteComment(@PathVariable Long postId, @PathVariable Long commentId) {
        commentService.deleteComment(postId, commentId);
    }
}
