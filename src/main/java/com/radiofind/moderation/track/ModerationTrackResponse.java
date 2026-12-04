package com.radiofind.moderation.track;

import com.radiofind.track.entity.TrackStatus;

import java.time.Instant;
import java.util.List;

public record ModerationTrackResponse(
    Long id,
    String title,
    String artistName,
    List<String> genres,
    TrackStatus status,
    Integer durationSeconds,
    String coverUrl,
    Instant createdAt) {
}
