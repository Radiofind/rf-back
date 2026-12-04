package com.radiofind.moderation.report;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.track.report.TrackReportStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class ModerationReportController {

  private final ModerationReportService moderationReportService;

  @GetMapping
  public PageResponse<ModerationReportResponse> getReports(
      @RequestParam(defaultValue = "OPEN") TrackReportStatus status,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
    return moderationReportService.getReports(status, page, size);
  }

  @PostMapping("/{reportId}/dismiss")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void dismiss(@PathVariable Long reportId) {
    moderationReportService.dismiss(reportId);
  }
}
