package kr.it.louter.domain.profile;

import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.service.CommentService;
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
    private final CommentService commentService;

    @GetMapping("/comments")
    public Page<MyCommentResponse> getMyComments(
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = authService.getCurrentUser().getUserId();
        return commentService.getMyComments(userId, pageable);
    }
}
