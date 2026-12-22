package com.radiofind.track.service;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.track.download.TrackDownloadPermissions;
import com.radiofind.track.dto.TrackResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.repository.TrackLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class TrackListing {

  private final TrackLikeRepository trackLikeRepository;

  private final TrackMapper trackMapper;

  private final AudioStreamTokens audioStreamTokens;

  private final TrackDownloadPermissions trackDownloadPermissions;

  public PageResponse<TrackResponse> forListener(Page<Track> tracks, long listenerId) {
    Set<Long> likedTrackIds = tracks.isEmpty()
        ? Set.of()
        : trackLikeRepository.findLikedTrackIds(listenerId, tracks.map(Track::getId).toList());
    Set<Long> downloadableTrackIds = trackDownloadPermissions.downloadableTrackIds(tracks.getContent(), listenerId);

    return PageResponse.of(tracks, track -> toListenerResponse(
        track,
        likedTrackIds.contains(track.getId()),
        downloadableTrackIds.contains(track.getId()),
        listenerId));
  }

  private TrackResponse toListenerResponse(Track track, boolean liked, boolean downloadable, long listenerId) {
    return trackMapper.toListenerResponse(
        track,
        audioStreamTokens.issue(track.getId(), downloadable),
        liked,
        listenerId,
        downloadable);
  }
}
