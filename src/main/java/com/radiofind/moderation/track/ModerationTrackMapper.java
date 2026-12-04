package com.radiofind.moderation.track;

import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackReviewFlag;
import com.radiofind.track.review.TrackReview;
import com.radiofind.track.service.TrackMapper;
import com.radiofind.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ModerationTrackMapper {

  private static final String AUDIO_URL = "/api/tracks/%d/audio?token=%s";

  private final TrackMapper trackMapper;

  public ModerationTrackResponse toResponse(Track track) {
    return new ModerationTrackResponse(
        track.getId(),
        track.getTitle(),
        track.getArtistName(),
        List.copyOf(track.getGenres()),
        track.getStatus(),
        track.getDurationSeconds(),
        trackMapper.coverUrl(track),
        track.getCreatedAt());
  }

  public ModerationTrackDetailsResponse toDetails(
      Track track,
      String audioToken,
      long openReports,
      List<TrackReviewFlag> flags,
      TrackReview latestReview) {
    return new ModerationTrackDetailsResponse(
        track.getId(),
        track.getTitle(),
        track.getArtistName(),
        fullName(track.getOwner()),
        track.getOwner().getPublicId(),
        List.copyOf(track.getGenres()),
        track.getDescription(),
        track.getStatus(),
        track.getDurationSeconds(),
        track.getAudioFormat(),
        track.getAudioSizeBytes(),
        trackMapper.coverUrl(track),
        AUDIO_URL.formatted(track.getId(), audioToken),
        track.getCreatedAt(),
        track.getUpdatedAt(),
        openReports,
        flags.stream().map(this::toFlag).toList(),
        latestReview != null ? toLatestReview(latestReview) : null);
  }

  private ModerationTrackDetailsResponse.ReviewFlag toFlag(TrackReviewFlag flag) {
    Track matched = flag.getMatchedTrack();

    return new ModerationTrackDetailsResponse.ReviewFlag(
        flag.getType(),
        matched.getId(),
        matched.getTitle(),
        matched.getArtistName(),
        flag.getSimilarity());
  }

  private ModerationTrackDetailsResponse.LatestReview toLatestReview(TrackReview review) {
    return new ModerationTrackDetailsResponse.LatestReview(
        review.getDecision(),
        review.getRejectionReason(),
        review.getComment(),
        review.getReviewer() != null ? fullName(review.getReviewer()) : null,
        review.getCreatedAt());
  }

  private String fullName(User user) {
    return (user.getName() + " " + user.getSurname()).trim();
  }
}
