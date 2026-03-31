package kr.it.louter.domain.study.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.study.dto.request.ClubReportRequest;
import kr.it.louter.domain.study.dto.response.ClubReportResponse;
import kr.it.louter.domain.study.service.ClubReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/club-report")
public class ClubReportController {
    private final ClubReportService clubReportService;

    @PostMapping
    public ClubReportResponse createClubReport(@RequestBody @Valid ClubReportRequest request) {
        return clubReportService.createClubReport(request);
    }

    @PostMapping("{clubReportId}/regenerate")
    public ClubReportResponse regenerateClubReport(@PathVariable Long clubReportId) {
        return clubReportService.regenerateClubReport(clubReportId);
    }

    @GetMapping
    public List<ClubReportResponse> getClubReports() {
        return clubReportService.getClubReports();
    }

    @GetMapping("/{clubReportId}")
    public ClubReportResponse getClubReport(@PathVariable Long clubReportId) {
        return clubReportService.getClubReport(clubReportId);
    }
}
