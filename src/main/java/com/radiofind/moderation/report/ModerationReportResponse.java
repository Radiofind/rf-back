package com.radiofind.moderation.report;

import com.radiofind.track.dto.TrackSummaryResponse;
import com.radiofind.track.report.TrackReportReason;
import com.radiofind.track.report.TrackReportStatus;

import java.time.Instant;
import java.util.UUID;

public record ModerationReportResponse(
    Long id,
    TrackSummaryResponse track,
    String reporterName,
    UUID reporterPublicId,
    TrackReportReason reason,
    String comment,
    TrackReportStatus status,
    Instant createdAt,
    Instant closedAt) {
}
