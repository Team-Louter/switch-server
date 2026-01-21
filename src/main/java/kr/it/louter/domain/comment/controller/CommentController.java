package kr.it.louter.domain.comment.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.comment.dto.request.CommentRequest;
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
            @PathVariable Long postId, @Valid @RequestBody CommentRequest commentRequest) {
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

    @PutMapping("/{commentId}")
    public CommentResponse updateComment(
            @PathVariable Long postId, @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest commentRequest) {
        return commentService.updateComment(postId, commentId, commentRequest);
    }

    @DeleteMapping("/{commentId}")
    public void deleteComment(@PathVariable Long postId, @PathVariable Long commentId) {
        commentService.deleteComment(postId, commentId);
    }
}
