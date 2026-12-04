package com.radiofind.track.review;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.entity.IllegalTrackStatusException;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.event.TrackDeletedEvent;
import com.radiofind.track.service.OwnTracks;
import com.radiofind.user.entity.User;
import com.radiofind.user.event.AccountDeletedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackReviewServiceTest {

  @Mock
  private OwnTracks ownTracks;

  @Mock
  private TrackReviewRepository trackReviewRepository;

  @InjectMocks
  private TrackReviewService trackReviewService;

  @Test
  void rejectedTrackIsExplainedByTheLatestRejection() {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).build());
    when(ownTracks.require(ada, 42L)).thenReturn(Track.builder().id(42L).status(TrackStatus.REJECTED).build());
    when(trackReviewRepository.findFirstByTrackIdAndDecisionOrderByCreatedAtDescIdDesc(42L, ReviewDecision.REJECTED))
        .thenReturn(Optional.of(TrackReview.builder()
            .rejectionReason(RejectionReason.AUDIO_QUALITY)
            .comment("Clipping in the chorus")
            .createdAt(Instant.parse("2026-11-05T10:00:00Z"))
            .build()));

    RejectionReasonResponse explained = trackReviewService.getRejectionReason(ada, 42L);

    assertEquals(
        new RejectionReasonResponse(
            RejectionReason.AUDIO_QUALITY, "Clipping in the chorus", Instant.parse("2026-11-05T10:00:00Z")),
        explained);
  }

  @Test
  void trackThatWasNotRejectedHasNoRejectionReason() {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).build());
    when(ownTracks.require(ada, 42L)).thenReturn(Track.builder().id(42L).status(TrackStatus.APPROVED).build());

    assertThrows(IllegalTrackStatusException.class, () -> trackReviewService.getRejectionReason(ada, 42L));
  }

  @Test
  void rejectedTrackWithoutRecordedDecisionHasNoReason() {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).build());
    when(ownTracks.require(ada, 42L)).thenReturn(Track.builder().id(42L).status(TrackStatus.REJECTED).build());
    when(trackReviewRepository.findFirstByTrackIdAndDecisionOrderByCreatedAtDescIdDesc(42L, ReviewDecision.REJECTED))
        .thenReturn(Optional.empty());

    ResponseStatusException error =
        assertThrows(ResponseStatusException.class, () -> trackReviewService.getRejectionReason(ada, 42L));

    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
  }

  @Test
  void decisionsOfADeletedTrackAreForgotten() {
    trackReviewService.forgetDeletedTrack(new TrackDeletedEvent(42L, User.builder().id(7L).build(), "T", "A", false));

    verify(trackReviewRepository).deleteByTrackId(42L);
  }

  @Test
  void decisionsOfADeletedModeratorStayWithoutTheirName() {
    trackReviewService.forgetDeletedReviewer(new AccountDeletedEvent(3L));

    verify(trackReviewRepository).forgetReviewer(3L);
  }
}
