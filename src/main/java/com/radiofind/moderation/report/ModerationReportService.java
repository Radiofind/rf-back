package com.radiofind.moderation.report;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.profile.service.DisplayName;
import com.radiofind.track.event.TrackReportClosedEvent;
import com.radiofind.track.report.TrackReport;
import com.radiofind.track.report.TrackReportRepository;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.track.service.TrackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class ModerationReportService {

  private final TrackReportRepository trackReportRepository;

  private final TrackMapper trackMapper;

  private final Clock clock;

  private final ApplicationEventPublisher eventPublisher;

  @Transactional(readOnly = true)
  public PageResponse<ModerationReportResponse> getReports(TrackReportStatus status, int page, int size) {
    Sort order = status == TrackReportStatus.OPEN
        ? Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"))
        : Sort.by(Sort.Order.desc("closedAt"), Sort.Order.desc("id"));

    return PageResponse.of(
        trackReportRepository.findByStatus(status, PageRequest.of(page, size, order)),
        this::toResponse);
  }

  @Transactional
  public void dismiss(Long reportId) {
    TrackReport report = trackReportRepository.findById(reportId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));

    report.dismiss(clock.instant());
    eventPublisher.publishEvent(
        new TrackReportClosedEvent(report.getReporter(), report.getTrack(), TrackReportStatus.DISMISSED));
  }

  private ModerationReportResponse toResponse(TrackReport report) {
    return new ModerationReportResponse(
        report.getId(),
        trackMapper.toSummary(report.getTrack()),
        DisplayName.of(report.getReporter()),
        report.getReporter().getPublicId(),
        report.getReason(),
        report.getComment(),
        report.getStatus(),
        report.getCreatedAt(),
        report.getClosedAt());
  }
}
