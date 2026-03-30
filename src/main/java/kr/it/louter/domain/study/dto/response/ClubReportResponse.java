package kr.it.louter.domain.study.dto.response;

import kr.it.louter.domain.study.entity.ClubReport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ClubReportResponse {
    private Long clubReportId;
    private Long scheduleId;
    private String scheduleTitle;
    private Integer month;
    private Integer weekNumber;
    private String activityContent;
    private LocalDateTime createdAt;

    public static ClubReportResponse from(ClubReport report) {
        return ClubReportResponse.builder()
                .clubReportId(report.getClubReportId())
                .scheduleId(report.getSchedule().getScheduleId())
                .scheduleTitle(report.getSchedule().getTitle())
                .month(report.getMonth())
                .weekNumber(report.getWeekNumber())
                .activityContent(report.getActivityContent())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
