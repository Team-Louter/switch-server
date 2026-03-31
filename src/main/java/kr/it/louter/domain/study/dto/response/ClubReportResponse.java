package kr.it.louter.domain.study.dto.response;

import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.study.entity.ClubReport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ClubReportResponse {
    private Long clubReportId;
    private List<Long> scheduleIds;
    private List<String> scheduleTitles;
    private Integer month;
    private Integer weekNumber;
    private String activityContent;
    private LocalDateTime createdAt;

    public static ClubReportResponse from(ClubReport report) {
        return ClubReportResponse.builder()
                .clubReportId(report.getClubReportId())
                .scheduleIds(report.getSchedules().stream()
                        .map(Schedule::getScheduleId)
                        .toList())
                .scheduleTitles(report.getSchedules().stream()
                        .map(Schedule::getTitle)
                        .toList())
                .month(report.getMonth())
                .weekNumber(report.getWeekNumber())
                .activityContent(report.getActivityContent())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
