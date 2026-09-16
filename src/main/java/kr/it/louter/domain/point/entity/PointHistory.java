package kr.it.louter.domain.point.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.global.common.BaseEntity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(
        name = "point_histories",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_point_history_source",
                columnNames = {"user_id", "point_type", "reference_id"}
        ),
        indexes = @Index(
                name = "idx_point_history_user_occurred",
                columnList = "user_id, occurred_at, point_history_id"
        )
)
public class PointHistory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_history_id")
    private Long pointHistoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "point_type", nullable = false, length = 50)
    private PointType pointType;

    // 획득은 양수, 사용은 음수로 저장한다.
    @Column(name = "amount", nullable = false)
    private Integer amount;

    // 원본 삭제 후에도 내역을 보존해야 하므로 도메인 엔티티 FK는 연결하지 않는다.
    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    // 구매 당시 아이템 이름처럼 변경될 수 있는 표시 값을 보존한다.
    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private LocalDateTime occurredAt;
}
