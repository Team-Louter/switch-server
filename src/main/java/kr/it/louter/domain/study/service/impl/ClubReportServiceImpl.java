package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.schedule.entity.Schedule;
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

    private String buildCombinedContent(Schedule schedule, Integer month, Integer weekNumber) {
        String clubContents = studyRepository.findAllByMonthAndWeekNumber(month, weekNumber)
                .stream()
                .filter(s -> s.getClubContent() != null)
                .map(s -> s.getClubContent())
                .collect(Collectors.joining("\n"));

        if (clubContents.isBlank()) {
            throw new StudyNotFoundException("해당 주차에 작성된 동아리 활동 내용이 없습니다.");
        }

        String scheduleContent = schedule.getContent() != null ? schedule.getContent() : "";

        return clubContents + scheduleContent;
    }

    @Override
    @Transactional
    public ClubReportResponse createClubReport(ClubReportRequest request) {
        Schedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new ScheduleNotFoundException("해당 스케쥴이 존재하지 않습니다."));

        String combined = buildCombinedContent(schedule, request.getMonth(), request.getWeekNumber());
        String activityContent = aiSummaryService.generateClubActivity(combined);

        ClubReport clubReport = clubReportRepository.findByMonthAndWeekNumber(request.getMonth(), request.getWeekNumber())
                .orElse(ClubReport.builder()
                        .schedule(schedule)
                        .month(request.getMonth())
                        .weekNumber(request.getWeekNumber())
                        .activityContent(activityContent)
                        .build());

        clubReport.updateActivityContent(activityContent);
        return ClubReportResponse.from(clubReportRepository.save(clubReport));
    }

    @Override
    @Transactional
    public ClubReportResponse regenerateClubReport(Long clubReportId) {
        ClubReport report = clubReportRepository.findById(clubReportId)
                .orElseThrow(() -> new ClubReportNotFoundException("해당 동아리 활동일지가 존재하지 않습니다."));

        String combined = buildCombinedContent(report.getSchedule(), report.getMonth(), report.getWeekNumber());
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
