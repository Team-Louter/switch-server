package kr.it.louter.domain.study.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "club_reports")
public class ClubReport extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_report_id")
    private Long clubReportId;

    @ManyToMany
    @JoinTable(
            name = "club_report_schedule",
            joinColumns = @JoinColumn(name = "club_report_id"),
            inverseJoinColumns = @JoinColumn(name = "schedule_id")
    )
    @Builder.Default
    private List<Schedule> schedules = new ArrayList<>();

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Column(name = "activity_content", nullable = false, length = 1000)
    private String activityContent;

    public void updateActivityContent(String activityContent) {
        this.activityContent = activityContent;
    }

    public void updateSchedules(List<Schedule> schedules) {
        this.schedules.clear();
        this.schedules.addAll(schedules);
    }
}
