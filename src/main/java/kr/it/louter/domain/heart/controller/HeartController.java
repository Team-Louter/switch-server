package kr.it.louter.domain.heart.controller;

import kr.it.louter.domain.heart.service.HeartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts/{postId}/heart")
public class HeartController {
    private final HeartService heartService;

    @PostMapping
    public ResponseEntity<Void> likeOrUnlikePost(@PathVariable Long postId) {
        heartService.likeOrUnlikePost(postId);
        return ResponseEntity.ok().build();
    }
}
