package kr.it.louter.domain.heart.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.heart.entity.Heart;
import kr.it.louter.domain.heart.repository.HeartRepository;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.entity.Post;
import kr.it.louter.domain.post.exception.PostNotFoundException;
import kr.it.louter.domain.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class HeartServiceImpl implements HeartService {
    private final HeartRepository heartRepository;
    private final PostRepository postRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public void likeOrUnlikePost(Long postId) {
        User currentUser = authService.getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException("게시글이 존재하지 않습니다."));

        heartRepository.findByUser_UserIdAndPost_PostId(currentUser.getUserId(), post.getPostId())
                .ifPresentOrElse(
                        heartRepository::delete,
                        () -> heartRepository.save(
                                new Heart(null, LocalDateTime.now(), post, currentUser)
                        )
                );
    }
}
