package kr.it.louter.domain.study.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "club_report")
public class ClubReport extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_report_id")
    private Long clubReportId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "activity_content", nullable = false, length = 1000)
    private String activityContent;

    public void updateActivityContent(String activityContent) {
        this.activityContent = activityContent;
    }
}
