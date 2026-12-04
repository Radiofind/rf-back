package com.radiofind.moderation.track;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.entity.Track;
import com.radiofind.track.event.TrackApprovedEvent;
import com.radiofind.track.event.TrackRejectedEvent;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.review.RejectionReason;
import com.radiofind.track.review.ReviewDecision;
import com.radiofind.track.review.TrackReview;
import com.radiofind.track.review.TrackReviewRepository;
import com.radiofind.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TrackDecisionService {

  private final TrackRepository trackRepository;

  private final TrackReviewRepository trackReviewRepository;

  private final UserRepository userRepository;

  private final ApplicationEventPublisher eventPublisher;

  @Transactional
  public void approve(CustomUserDetails reviewer, Long trackId, ApproveTrackRequest request) {
    Track track = lockedTrack(trackId);

    track.approve();
    record(reviewer, track, ReviewDecision.APPROVED, null, request.comment());
    eventPublisher.publishEvent(new TrackApprovedEvent(track));
  }

  @Transactional
  public void reject(CustomUserDetails reviewer, Long trackId, RejectTrackRequest request) {
    Track track = lockedTrack(trackId);

    track.reject();
    record(reviewer, track, ReviewDecision.REJECTED, request.reason(), request.comment());
    eventPublisher.publishEvent(new TrackRejectedEvent(track));
  }

  private Track lockedTrack(Long trackId) {
    return trackRepository.findForDecision(trackId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Track not found"));
  }

  private void record(
      CustomUserDetails reviewer,
      Track track,
      ReviewDecision decision,
      RejectionReason reason,
      String comment) {
    trackReviewRepository.save(TrackReview.builder()
        .track(track)
        .reviewer(userRepository.getReferenceById(reviewer.getUser().getId()))
        .decision(decision)
        .rejectionReason(reason)
        .comment(comment == null || comment.isBlank() ? null : comment.trim())
        .build());
  }
}
