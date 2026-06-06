package kr.it.louter.domain.heart.controller;

import kr.it.louter.domain.heart.dto.HeartUserResponse;
import kr.it.louter.domain.heart.service.HeartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/heart")
public class HeartController {
    private final HeartService heartService;

    @PostMapping
    public ResponseEntity<?> likeOrUnlikePost(@PathVariable Long postId) {
        boolean liked = heartService.likeOrUnlikePost(postId);
        return ResponseEntity.ok(Map.of("liked", liked));
    }

    @GetMapping("/users")
    public List<HeartUserResponse> getLikedUsers(@PathVariable Long postId) {
        return heartService.getLikedUsers(postId);
    }
}
