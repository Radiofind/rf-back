package com.radiofind.moderation.track;

import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.report.TrackReportRepository;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.repository.TrackReviewFlagRepository;
import com.radiofind.track.review.TrackReviewRepository;
import com.radiofind.track.service.AudioStreamTokens;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModerationTrackServiceTest {

  @Mock
  private TrackRepository trackRepository;

  @Mock
  private TrackReportRepository trackReportRepository;

  @Mock
  private TrackReviewFlagRepository trackReviewFlagRepository;

  @Mock
  private TrackReviewRepository trackReviewRepository;

  @Mock
  private AudioStreamTokens audioStreamTokens;

  @Mock
  private ModerationTrackMapper moderationTrackMapper;

  @InjectMocks
  private ModerationTrackService moderationTrackService;

  @Test
  void overviewCountsSubmittedTracksPerStatusAndOpenReports() {
    when(trackRepository.countByStatus(TrackStatus.PENDING_REVIEW)).thenReturn(32L);
    when(trackRepository.countByStatus(TrackStatus.APPROVED)).thenReturn(186L);
    when(trackRepository.countByStatus(TrackStatus.REJECTED)).thenReturn(30L);
    when(trackReportRepository.countByStatus(TrackReportStatus.OPEN)).thenReturn(4L);

    ModerationOverviewResponse overview = moderationTrackService.getOverview();

    assertEquals(new ModerationOverviewResponse(248L, 32L, 186L, 30L, 4L), overview);
  }

  @Test
  void draftIsNotShownToModerators() {
    when(trackRepository.findById(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).status(TrackStatus.DRAFT).build()));

    ResponseStatusException error =
        assertThrows(ResponseStatusException.class, () -> moderationTrackService.getDetails(42L));

    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
  }
}
