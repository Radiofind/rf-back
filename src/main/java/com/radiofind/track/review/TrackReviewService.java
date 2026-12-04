package com.radiofind.track.review;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.event.TrackDeletedEvent;
import com.radiofind.track.service.OwnTracks;
import com.radiofind.user.event.AccountDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TrackReviewService {

  private final OwnTracks ownTracks;

  private final TrackReviewRepository trackReviewRepository;

  @Transactional(readOnly = true)
  public RejectionReasonResponse getRejectionReason(CustomUserDetails userDetails, Long trackId) {
    Track track = ownTracks.require(userDetails, trackId);
    track.requireStatus(TrackStatus.REJECTED, "explained as rejected");

    return trackReviewRepository
        .findFirstByTrackIdAndDecisionOrderByCreatedAtDescIdDesc(trackId, ReviewDecision.REJECTED)
        .map(review -> new RejectionReasonResponse(
            review.getRejectionReason(),
            review.getComment(),
            review.getCreatedAt()))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rejection reason not found"));
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void forgetDeletedTrack(TrackDeletedEvent event) {
    trackReviewRepository.deleteByTrackId(event.trackId());
  }

  @EventListener
  @Transactional(propagation = Propagation.MANDATORY)
  public void forgetDeletedReviewer(AccountDeletedEvent event) {
    trackReviewRepository.forgetReviewer(event.userId());
  }
}
