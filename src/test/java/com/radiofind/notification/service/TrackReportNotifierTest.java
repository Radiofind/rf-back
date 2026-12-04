package com.radiofind.notification.service;

import com.radiofind.notification.entity.Notification;
import com.radiofind.notification.entity.NotificationType;
import com.radiofind.notification.repository.NotificationRepository;
import com.radiofind.track.entity.Track;
import com.radiofind.track.event.TrackReportClosedEvent;
import com.radiofind.track.event.TrackReportedEvent;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.user.entity.Role;
import com.radiofind.user.entity.User;
import com.radiofind.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackReportNotifierTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private NotificationRepository notificationRepository;

  @Captor
  private ArgumentCaptor<List<Notification>> notifications;

  @InjectMocks
  private TrackReportNotifier trackReportNotifier;

  @Test
  void everyAdminIsAlertedAboutTheReportedTrack() {
    User grace = User.builder().id(1L).build();
    User linus = User.builder().id(2L).build();
    Track track = Track.builder().id(42L).build();
    when(userRepository.findAllByRole(Role.ADMIN)).thenReturn(List.of(grace, linus));

    trackReportNotifier.notifyAdmins(new TrackReportedEvent(track));

    verify(notificationRepository).saveAll(notifications.capture());
    assertEquals(
        List.of(grace, linus),
        notifications.getValue().stream().map(Notification::getRecipient).toList());
    assertEquals(
        List.of(NotificationType.TRACK_REPORTED, NotificationType.TRACK_REPORTED),
        notifications.getValue().stream().map(Notification::getType).toList());
  }

  @ParameterizedTest
  @CsvSource({ "DISMISSED, REPORT_DISMISSED", "RESOLVED, REPORT_RESOLVED" })
  void reporterIsToldHowTheReportWasClosed(TrackReportStatus outcome, NotificationType expected) {
    User ada = User.builder().id(7L).build();
    Track track = Track.builder().id(42L).build();
    ArgumentCaptor<Notification> notification = ArgumentCaptor.forClass(Notification.class);

    trackReportNotifier.notifyReporter(new TrackReportClosedEvent(ada, track, outcome));

    verify(notificationRepository).save(notification.capture());
    assertEquals(ada, notification.getValue().getRecipient());
    assertEquals(track, notification.getValue().getTrack());
    assertEquals(expected, notification.getValue().getType());
  }
}
