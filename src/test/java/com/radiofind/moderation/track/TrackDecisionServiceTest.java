package com.radiofind.moderation.track;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.entity.IllegalTrackStatusException;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.event.TrackApprovedEvent;
import com.radiofind.track.event.TrackRejectedEvent;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.review.RejectionReason;
import com.radiofind.track.review.ReviewDecision;
import com.radiofind.track.review.TrackReview;
import com.radiofind.track.review.TrackReviewRepository;
import com.radiofind.user.entity.User;
import com.radiofind.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackDecisionServiceTest {

  @Mock
  private TrackRepository trackRepository;

  @Mock
  private TrackReviewRepository trackReviewRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private TrackDecisionService trackDecisionService;

  @Test
  void approvedTrackIsPublishedAndTheDecisionIsRecordedForTheOwner() {
    User moderator = User.builder().id(3L).build();
    Track track = Track.builder().id(42L).status(TrackStatus.PENDING_REVIEW).build();
    when(trackRepository.findForDecision(42L)).thenReturn(Optional.of(track));
    when(userRepository.getReferenceById(3L)).thenReturn(moderator);
    ArgumentCaptor<TrackReview> review = ArgumentCaptor.forClass(TrackReview.class);

    trackDecisionService.approve(new CustomUserDetails(moderator), 42L, new ApproveTrackRequest("  Great mix  "));

    assertEquals(TrackStatus.APPROVED, track.getStatus());
    verify(trackReviewRepository).save(review.capture());
    assertEquals(ReviewDecision.APPROVED, review.getValue().getDecision());
    assertSame(moderator, review.getValue().getReviewer());
    assertEquals("Great mix", review.getValue().getComment());
    verify(eventPublisher).publishEvent(new TrackApprovedEvent(track));
  }

  @Test
  void approvalWithoutCommentStoresNone() {
    User moderator = User.builder().id(3L).build();
    when(trackRepository.findForDecision(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).status(TrackStatus.PENDING_REVIEW).build()));
    when(userRepository.getReferenceById(3L)).thenReturn(moderator);
    ArgumentCaptor<TrackReview> review = ArgumentCaptor.forClass(TrackReview.class);

    trackDecisionService.approve(new CustomUserDetails(moderator), 42L, new ApproveTrackRequest("   "));

    verify(trackReviewRepository).save(review.capture());
    assertNull(review.getValue().getComment());
  }

  @Test
  void rejectedTrackNeedsChangesAndKeepsTheReasonForTheOwner() {
    User moderator = User.builder().id(3L).build();
    Track track = Track.builder().id(42L).status(TrackStatus.APPROVED).build();
    when(trackRepository.findForDecision(42L)).thenReturn(Optional.of(track));
    when(userRepository.getReferenceById(3L)).thenReturn(moderator);
    ArgumentCaptor<TrackReview> review = ArgumentCaptor.forClass(TrackReview.class);

    trackDecisionService.reject(
        new CustomUserDetails(moderator), 42L, new RejectTrackRequest(RejectionReason.COPYRIGHT, "Sample not cleared"));

    assertEquals(TrackStatus.REJECTED, track.getStatus());
    verify(trackReviewRepository).save(review.capture());
    assertEquals(ReviewDecision.REJECTED, review.getValue().getDecision());
    assertEquals(RejectionReason.COPYRIGHT, review.getValue().getRejectionReason());
    assertEquals("Sample not cleared", review.getValue().getComment());
    verify(eventPublisher).publishEvent(new TrackRejectedEvent(track));
  }

  @Test
  void trackDecidedByAnotherModeratorMeanwhileIsNotDecidedAgain() {
    User moderator = User.builder().id(3L).build();
    when(trackRepository.findForDecision(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).status(TrackStatus.APPROVED).build()));

    assertThrows(IllegalTrackStatusException.class,
        () -> trackDecisionService.approve(new CustomUserDetails(moderator), 42L, new ApproveTrackRequest(null)));

    verifyNoInteractions(trackReviewRepository, eventPublisher);
  }

  @Test
  void unknownTrackIsNotFound() {
    User moderator = User.builder().id(3L).build();
    when(trackRepository.findForDecision(42L)).thenReturn(Optional.empty());

    ResponseStatusException error = assertThrows(ResponseStatusException.class,
        () -> trackDecisionService.reject(
            new CustomUserDetails(moderator), 42L, new RejectTrackRequest(RejectionReason.OTHER, "Why")));

    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
  }
}
