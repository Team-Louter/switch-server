package kr.it.louter.domain.profile.entity.embedded;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import kr.it.louter.domain.profile.entity.UnlockConditionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Embeddable
public class UnlockCondition {

    @Enumerated(EnumType.STRING)
    @Column(name = "unlock_condition_type", nullable = false)
    private UnlockConditionType unlockConditionType;

    @Column(name = "required_count", nullable = false)
    private int requiredCount;
}