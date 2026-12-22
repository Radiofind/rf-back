package com.radiofind.moderation.track;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.report.TrackReportRepository;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.repository.TrackReviewFlagRepository;
import com.radiofind.track.repository.TrackSpecifications;
import com.radiofind.track.review.TrackReviewRepository;
import com.radiofind.track.service.AudioStreamTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ModerationTrackService {

  private final TrackRepository trackRepository;

  private final TrackReportRepository trackReportRepository;

  private final TrackReviewFlagRepository trackReviewFlagRepository;

  private final TrackReviewRepository trackReviewRepository;

  private final AudioStreamTokens audioStreamTokens;

  private final ModerationTrackMapper moderationTrackMapper;

  @Transactional(readOnly = true)
  public PageResponse<ModerationTrackResponse> getTracks(ModerationTrackQuery query) {
    Specification<Track> filter = Specification.allOf(
        TrackSpecifications.submitted(),
        TrackSpecifications.inStatus(query.status()),
        TrackSpecifications.taggedWith(query.genre()),
        TrackSpecifications.titleOrArtistContains(query.search()));

    return PageResponse.of(
        trackRepository.findAll(
            filter,
            PageRequest.of(query.page(), query.size(), query.sort().toSort(query.direction()))),
        moderationTrackMapper::toResponse);
  }

  @Transactional(readOnly = true)
  public ModerationOverviewResponse getOverview() {
    long pendingReview = trackRepository.countByStatus(TrackStatus.PENDING_REVIEW);
    long approved = trackRepository.countByStatus(TrackStatus.APPROVED);
    long rejected = trackRepository.countByStatus(TrackStatus.REJECTED);

    return new ModerationOverviewResponse(
        pendingReview + approved + rejected,
        pendingReview,
        approved,
        rejected,
        trackReportRepository.countByStatus(TrackReportStatus.OPEN));
  }

  @Transactional(readOnly = true)
  public ModerationTrackDetailsResponse getDetails(Long trackId) {
    Track track = trackRepository.findById(trackId)
        .filter(candidate -> candidate.getStatus() != TrackStatus.DRAFT)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Track not found"));

    return moderationTrackMapper.toDetails(
        track,
        audioStreamTokens.issue(trackId, false),
        trackReportRepository.countByTrackIdAndStatus(trackId, TrackReportStatus.OPEN),
        trackReviewFlagRepository.findByTrackIdOrderBySimilarityDesc(trackId),
        trackReviewRepository.findFirstByTrackIdOrderByCreatedAtDescIdDesc(trackId).orElse(null));
  }
}
