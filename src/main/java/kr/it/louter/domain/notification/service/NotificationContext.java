package kr.it.louter.domain.notification.service;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.notification.entity.NotificationTargetType;

public record NotificationContext(
        User actor,
        boolean anonymousActor,
        String actorDisplayName,
        NotificationTargetType targetType,
        Long targetId,
        Long targetParentId
) {
    public static NotificationContext actor(
            User actor,
            NotificationTargetType targetType,
            Long targetId,
            Long targetParentId
    ) {
        return new NotificationContext(
                actor,
                false,
                null,
                targetType,
                targetId,
                targetParentId
        );
    }

    public static NotificationContext anonymous(
            String actorDisplayName,
            NotificationTargetType targetType,
            Long targetId,
            Long targetParentId
    ) {
        return new NotificationContext(
                null,
                true,
                actorDisplayName,
                targetType,
                targetId,
                targetParentId
        );
    }

    public static NotificationContext system() {
        return new NotificationContext(
                null,
                false,
                null,
                null,
                null,
                null
        );
    }
}
