package kr.it.louter.domain.typing.entity;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "typing_result")
public class TypingResult extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Long resultId;

    @Column(name = "best_speed")
    private Integer bestSpeed;

    @Column(name = "accuracy", precision = 5, scale = 2)
    private BigDecimal accuracy;

    @Column(name = "elapsed_time")
    private Integer elapsedTime;

    @Column(name = "average_speed", precision = 6, scale = 2)
    private BigDecimal averageSpeed;

    @Column(name = "typing_rank")
    private Integer typingRank;
}
