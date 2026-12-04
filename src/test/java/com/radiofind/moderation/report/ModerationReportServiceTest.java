package com.radiofind.moderation.report;

import com.radiofind.track.entity.Track;
import com.radiofind.track.event.TrackReportClosedEvent;
import com.radiofind.track.report.TrackReport;
import com.radiofind.track.report.TrackReportRepository;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.track.service.TrackMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.radiofind.user.entity.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModerationReportServiceTest {

  private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");

  @Mock
  private TrackReportRepository trackReportRepository;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @Test
  void dismissedReportIsClosedNowAndItsReporterIsTold() {
    ModerationReportService service = new ModerationReportService(
        trackReportRepository, new TrackMapper(), Clock.fixed(NOW, ZoneOffset.UTC), eventPublisher);
    User ada = User.builder().id(7L).build();
    Track track = Track.builder().id(42L).build();
    TrackReport report = TrackReport.builder().id(5L).reporter(ada).track(track).status(TrackReportStatus.OPEN).build();
    when(trackReportRepository.findById(5L)).thenReturn(Optional.of(report));

    service.dismiss(5L);

    assertEquals(TrackReportStatus.DISMISSED, report.getStatus());
    assertEquals(NOW, report.getClosedAt());
    verify(eventPublisher).publishEvent(new TrackReportClosedEvent(ada, track, TrackReportStatus.DISMISSED));
  }

  @Test
  void closedReportCannotBeDismissedAgain() {
    ModerationReportService service =
        new ModerationReportService(
        trackReportRepository, new TrackMapper(), Clock.fixed(NOW, ZoneOffset.UTC), eventPublisher);
    when(trackReportRepository.findById(5L))
        .thenReturn(Optional.of(TrackReport.builder().id(5L).status(TrackReportStatus.RESOLVED).build()));

    ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.dismiss(5L));

    assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    verifyNoInteractions(eventPublisher);
  }

  @Test
  void unknownReportIsNotFound() {
    ModerationReportService service =
        new ModerationReportService(
        trackReportRepository, new TrackMapper(), Clock.fixed(NOW, ZoneOffset.UTC), eventPublisher);
    when(trackReportRepository.findById(5L)).thenReturn(Optional.empty());

    ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.dismiss(5L));

    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
  }
}
