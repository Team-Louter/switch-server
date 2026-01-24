package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.dto.request.UpdateProfileRequest;
import kr.it.louter.domain.profile.dto.response.ProfileResponse;
import kr.it.louter.domain.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;
    private final HeartService heartService;

    // 프로필 조회
    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile() {
        User currentUser = authService.getCurrentUser();
        Long userId = currentUser.getUserId();

        return ProfileResponse.builder()
                .userId(userId)
                .userName(currentUser.getUserName())
                .userEmail(currentUser.getUserEmail())
                .grade(currentUser.getGrade())
                .classRoom(currentUser.getClassRoom())
                .number(currentUser.getNumber())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .postCount(postService.countMyPosts(userId))
                .commentCount(commentService.countMyComments(userId))
                .likedPostCount(heartService.countMyHearts(userId))
                .receivedLikeCount(heartService.getMyReceivedLikeCount())
                .build();
    }

    // 프로필 수정
    @Override
    @Transactional
    public ProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User currentUser = authService.getCurrentUser();
        if (request.getUserName() != null) {
            currentUser.setUserName(request.getUserName());
        }
        if (request.getProfileImageUrl() != null) {
            currentUser.setProfileImageUrl(request.getProfileImageUrl());
        }
        if (request.getHakbun() != null) {
            currentUser.setHakbun(request.getHakbun());
        }
        return ProfileResponse.from(currentUser,
                postService.countMyPosts(currentUser.getUserId()),
                commentService.countMyComments(currentUser.getUserId()),
                heartService.countMyHearts(currentUser.getUserId()),
                heartService.getMyReceivedLikeCount());
    }
}
