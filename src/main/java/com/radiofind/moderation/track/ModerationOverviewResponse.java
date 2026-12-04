package com.radiofind.moderation.track;

public record ModerationOverviewResponse(
    long total,
    long pendingReview,
    long approved,
    long rejected,
    long openReports) {
}
