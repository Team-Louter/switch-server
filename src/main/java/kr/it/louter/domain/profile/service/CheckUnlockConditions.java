package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.entity.UnlockConditions;

import java.util.List;

public interface CheckUnlockConditions {
    boolean isUnlocked(List<UnlockConditions> unlockConditionsList);
}
