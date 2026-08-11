package kr.it.louter.domain.profile.service.impl;

import kr.it.louter.domain.profile.entity.UnlockConditions;
import kr.it.louter.domain.profile.service.CheckUnlockConditions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckUnlockConditionsImpl implements CheckUnlockConditions {

    @Override
    public boolean isUnlocked(List<UnlockConditions> unlockConditionsList) {

        if (unlockConditionsList.isEmpty()) {
            return true;
        }
        for ( UnlockConditions unlockConditions : unlockConditionsList ) {

            // 해금 조건(UnlockConditions enum )이 추가되면, 여기에 검증 로직을 추가하면 됩니다
            // 안되면 else{return false;} 하면 돼요.

        }

        return true;
    }
}
