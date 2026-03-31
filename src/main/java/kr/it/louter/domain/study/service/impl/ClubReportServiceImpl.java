package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.schedule.entity.Schedule;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import kr.it.louter.domain.schedule.exception.ScheduleNotFoundException;
import kr.it.louter.domain.schedule.repository.ScheduleRepository;
import kr.it.louter.domain.study.dto.request.ClubReportRequest;
import kr.it.louter.domain.study.dto.response.ClubReportResponse;
import kr.it.louter.domain.study.entity.ClubReport;
import kr.it.louter.domain.study.exception.ClubReportNotFoundException;
import kr.it.louter.domain.study.exception.StudyNotFoundException;
import kr.it.louter.domain.study.repository.ClubReportRepository;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.AiSummaryService;
import kr.it.louter.domain.study.service.ClubReportService;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubReportServiceImpl implements ClubReportService {
    private final ClubReportRepository clubReportRepository;
    private final ScheduleRepository scheduleRepository;
    private final AiSummaryService aiSummaryService;
    private final StudyService studyService;
    private final StudyRepository studyRepository;

    private String buildCombinedContent(List<Schedule> schedules, Integer month, Integer weekNumber) {
        String scheduleContents = schedules.stream()
                .filter(s -> s.getContent() != null)
                .map(s -> s.getContent())
                .collect(Collectors.joining("\n"));

        String clubContents = studyRepository.findAllByMonthAndWeekNumber(month, weekNumber)
                .stream()
                .filter(s -> s.getClubContent() != null)
                .map(s -> s.getClubContent())
                .collect(Collectors.joining("\n"));

        if (clubContents.isBlank()) {
            throw new StudyNotFoundException("해당 주차에 작성된 동아리 활동 내용이 없습니다.");
        }

        return (scheduleContents.isBlank() ? "" : scheduleContents) + clubContents;
    }

    @Override
    @Transactional
    public ClubReportResponse createClubReport(ClubReportRequest request) {
        List<Schedule> schedules = scheduleRepository.findAllById(request.getScheduleIds());
        if (schedules.size() != request.getScheduleIds().size()) {
            throw new ScheduleNotFoundException("존재하지 않는 스케쥴이 포함되어 있습니다.");
        }

        String combined = buildCombinedContent(schedules, request.getMonth(), request.getWeekNumber());
        String activityContent = aiSummaryService.generateClubActivity(combined);

        ClubReport clubReport = clubReportRepository.
                findByMonthAndWeekNumber(request.getMonth(), request.getWeekNumber())
                .orElse(ClubReport.builder()
                        .month(request.getMonth())
                        .weekNumber(request.getWeekNumber())
                        .activityContent(activityContent)
                        .build());

        clubReport.updateSchedules(schedules);
        clubReport.updateActivityContent(activityContent);
        return ClubReportResponse.from(clubReportRepository.save(clubReport));
    }

    @Override
    @Transactional
    public ClubReportResponse regenerateClubReport(Long clubReportId) {
        ClubReport report = clubReportRepository.findById(clubReportId)
                .orElseThrow(() -> new ClubReportNotFoundException("해당 동아리 활동일지가 존재하지 않습니다."));

        String combined = buildCombinedContent(report.getSchedules(), report.getMonth(), report.getWeekNumber());
        String activityContent = aiSummaryService.generateClubActivity(combined);

        report.updateActivityContent(activityContent);
        return ClubReportResponse.from(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClubReportResponse> getClubReports() {
        return clubReportRepository.findAllByOrderByMonthAscWeekNumberAsc()
                .stream()
                .map(ClubReportResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClubReportResponse getClubReport(Long clubReportId) {
        return ClubReportResponse.from(
                clubReportRepository.findById(clubReportId)
                        .orElseThrow(() -> new ClubReportNotFoundException("해당 동아리 활동일지가 존재하지 않습니다."))
        );
    }

}
