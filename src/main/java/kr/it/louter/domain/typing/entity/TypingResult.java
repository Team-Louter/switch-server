package kr.it.louter.domain.typing.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id")
    private List<TypingProblem> problem;

    @Column(name = "typing_speed")
    private int typingSpeed;

    @Column(name = "accuracy", precision = 5, scale = 2)
    private BigDecimal accuracy;

    @Column(name = "elapsed_time")
    private int elapsedTime;

    @Column(name = "average_speed", precision = 6, scale = 2)
    private BigDecimal averageSpeed;
}
