package com.radiofind.track.download;

import com.radiofind.settings.service.SettingsService;
import com.radiofind.track.entity.Track;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrackDownloadPermissions {

  private final SettingsService settingsService;

  public boolean permits(Track track, long userId) {
    return isOwnedBy(track, userId) || settingsService.allowsDownloads(track.getOwner().getId());
  }

  public Set<Long> downloadableTrackIds(Collection<Track> tracks, long userId) {
    List<Long> otherOwnerIds = tracks.stream()
        .map(track -> track.getOwner().getId())
        .filter(ownerId -> ownerId != userId)
        .distinct()
        .toList();
    Set<Long> allowingOwnerIds = otherOwnerIds.isEmpty()
        ? Set.of()
        : settingsService.usersAllowingDownloads(otherOwnerIds);

    return tracks.stream()
        .filter(track -> isOwnedBy(track, userId) || allowingOwnerIds.contains(track.getOwner().getId()))
        .map(Track::getId)
        .collect(Collectors.toSet());
  }

  private static boolean isOwnedBy(Track track, long userId) {
    return track.getOwner().getId() == userId;
  }
}
