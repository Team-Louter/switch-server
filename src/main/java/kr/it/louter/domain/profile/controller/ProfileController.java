package kr.it.louter.domain.profile.controller;

import kr.it.louter.domain.auth.dto.request.SendVerificationEmailRequest;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.dto.response.MyCommentResponse;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.dto.response.MyPostResponse;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;
import kr.it.louter.domain.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/me")
public class ProfileController {
    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;
    private final HeartService heartService;
    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getMyProfile() {
        return profileService.getMyProfile();
    }

    @PutMapping("/profile")
    public ProfileResponse updateMyProfile(@RequestBody UpdateProfileRequest request) {
        return profileService.updateMyProfile(request);
    }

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

    // 이메일 전송
    @GetMapping("/withdrawal")
    public ResponseEntity<String> sendVerificationCode() {
        try {
            profileService.sendWithdrawalEmail();
            return ResponseEntity.ok("전송 완료");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("전송 실패: " + e.getMessage());
        }
    }

    // 이메일 인증
    @GetMapping("/withdrawal/verify")
    public ResponseEntity<String> verifyCode(
            @RequestParam String inputCode) {
        if (profileService.verifyEmail(inputCode)) {
            profileService.deleteByEmail();
            return ResponseEntity.ok("인증 성공 및 탈퇴 완료");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("인증 실패");
        }
    }
}
