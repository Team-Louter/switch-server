package kr.it.louter.domain.profile.service;

import kr.it.louter.domain.profile.entity.UnlockCondition;

import java.util.List;

public interface CheckUnlockConditions {
    boolean isUnlocked(List<UnlockCondition> unlockConditionList);
}
