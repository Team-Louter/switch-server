package kr.it.louter.domain.study.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "studies")
public class Study extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_id", nullable = false)
    private Long studyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "title", length = 30, nullable = false)
    private String title;

    @Column(name = "own_content", length = 1000)
    private String ownContent;

    @Column(name = "club_content", length = 1000)
    private String clubContent;

    @Column(name = "full_content", length = 2000)
    private String fullContent;

    @Column(name = "summary", length = 500)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    public void updateSummary(String summary) {
        this.summary = summary;
    }
}
