package com.radiofind.track.download;

import com.radiofind.settings.service.SettingsService;
import com.radiofind.track.entity.Track;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackDownloadPermissionsTest {

  @Mock
  private SettingsService settingsService;

  @InjectMocks
  private TrackDownloadPermissions trackDownloadPermissions;

  @Test
  void ownerMayDownloadTheOwnTrackEvenWithDownloadsTurnedOff() {
    Track track = Track.builder().id(42L).owner(User.builder().id(7L).build()).build();

    boolean permitted = trackDownloadPermissions.permits(track, 7L);

    assertTrue(permitted);
    verifyNoInteractions(settingsService);
  }

  @Test
  void otherUserMayDownloadWhenTheOwnerAllowsDownloads() {
    Track track = Track.builder().id(42L).owner(User.builder().id(1L).build()).build();
    when(settingsService.allowsDownloads(1L)).thenReturn(true);

    boolean permitted = trackDownloadPermissions.permits(track, 7L);

    assertTrue(permitted);
  }

  @Test
  void otherUserMayNotDownloadWhenTheOwnerTurnedDownloadsOff() {
    Track track = Track.builder().id(42L).owner(User.builder().id(1L).build()).build();
    when(settingsService.allowsDownloads(1L)).thenReturn(false);

    boolean permitted = trackDownloadPermissions.permits(track, 7L);

    assertFalse(permitted);
  }

  @Test
  void downloadableTracksAreTheOwnOnesAndThoseOfOwnersAllowingDownloads() {
    Track own = Track.builder().id(41L).owner(User.builder().id(7L).build()).build();
    Track allowed = Track.builder().id(42L).owner(User.builder().id(1L).build()).build();
    Track forbidden = Track.builder().id(43L).owner(User.builder().id(2L).build()).build();
    Track alsoAllowed = Track.builder().id(44L).owner(User.builder().id(1L).build()).build();
    when(settingsService.usersAllowingDownloads(List.of(1L, 2L))).thenReturn(Set.of(1L));

    Set<Long> downloadable = trackDownloadPermissions.downloadableTrackIds(
        List.of(own, allowed, forbidden, alsoAllowed), 7L);

    assertEquals(Set.of(41L, 42L, 44L), downloadable);
  }

  @Test
  void pageOfOwnTracksNeedsNoSettingsLookup() {
    Track own = Track.builder().id(41L).owner(User.builder().id(7L).build()).build();

    Set<Long> downloadable = trackDownloadPermissions.downloadableTrackIds(List.of(own), 7L);

    assertEquals(Set.of(41L), downloadable);
    verifyNoInteractions(settingsService);
  }
}
