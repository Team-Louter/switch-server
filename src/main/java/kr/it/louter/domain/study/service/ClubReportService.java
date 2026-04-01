package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.request.ClubReportRequest;
import kr.it.louter.domain.study.dto.response.ClubReportResponse;

import java.util.List;

public interface ClubReportService {
    ClubReportResponse createClubReport(ClubReportRequest request);
    ClubReportResponse regenerateClubReport(Long clubReportId);
    List<ClubReportResponse> getClubReports();
    ClubReportResponse getClubReport(Long clubReportId);
}
