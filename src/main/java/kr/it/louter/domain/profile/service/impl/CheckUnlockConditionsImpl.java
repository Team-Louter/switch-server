package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.comment.service.CommentService;
import kr.it.louter.domain.heart.service.HeartService;
import kr.it.louter.domain.post.service.PostService;
import kr.it.louter.domain.profile.entity.UnlockConditionType;
import kr.it.louter.domain.profile.entity.embedded.UnlockCondition;
import kr.it.louter.domain.profile.service.CheckUnlockConditions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckUnlockConditionsImpl implements CheckUnlockConditions {

    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;
    private final HeartService heartService;

    @Override
    public boolean isUnlocked(List<UnlockCondition> unlockConditionList) {

        User currentUser = authService.getCurrentUser();

        if (unlockConditionList.isEmpty()) {
            return true;
        }
        for ( UnlockCondition unlockCondition : unlockConditionList ) {
            long currentCount = getUserActivityCount(currentUser, unlockCondition.getUnlockConditionType());

            if (currentCount < unlockCondition.getRequiredCount()) {
                return false;
            }
        }

        return true;
    }

    private long getUserActivityCount(User user, UnlockConditionType unlockConditionType) {
        return switch (unlockConditionType) {
            case POST_COUNT -> postService.countMyPosts(user.getUserId());
            case COMMENT_COUNT -> commentService.countMyComments(user.getUserId());
            case RECEIVED_HEART -> heartService.getMyReceivedLikeCount();
            case GIVE_HEART -> heartService.countMyHearts(user.getUserId());
        };
    }
}
