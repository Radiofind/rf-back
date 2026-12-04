package com.radiofind.moderation.track;

import com.radiofind.storage.service.AudioType;
import com.radiofind.track.entity.TrackReviewFlagType;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.review.RejectionReason;
import com.radiofind.track.review.ReviewDecision;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ModerationTrackDetailsResponse(
    Long id,
    String title,
    String artistName,
    String uploaderName,
    UUID uploaderPublicId,
    List<String> genres,
    String description,
    TrackStatus status,
    Integer durationSeconds,
    AudioType audioFormat,
    long audioSizeBytes,
    String coverUrl,
    String audioUrl,
    Instant createdAt,
    Instant updatedAt,
    long openReports,
    List<ReviewFlag> flags,
    LatestReview latestReview) {

  public record ReviewFlag(
      TrackReviewFlagType type,
      Long matchedTrackId,
      String matchedTrackTitle,
      String matchedArtistName,
      double similarity) {
  }

  public record LatestReview(
      ReviewDecision decision,
      RejectionReason reason,
      String comment,
      String reviewerName,
      Instant reviewedAt) {
  }
}
