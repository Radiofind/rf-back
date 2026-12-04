package com.radiofind.track.details;

import com.radiofind.profile.access.ProfileAccessResolver;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackDetailsResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.repository.TrackLikeRepository;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.service.TrackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ListenerTrackDetailsService {

  private final TrackRepository trackRepository;

  private final TrackLikeRepository trackLikeRepository;

  private final ProfileAccessResolver profileAccessResolver;

  private final TrackMapper trackMapper;

  @Transactional(readOnly = true)
  public TrackDetailsResponse getDetails(CustomUserDetails viewer, Long trackId) {
    long viewerId = viewer.getUser().getId();
    Track track = trackRepository.findById(trackId).orElseThrow(ListenerTrackDetailsService::notFound);

    if (track.getOwner().getId() == viewerId) {
      return trackMapper.toDetails(track);
    }

    if (track.getStatus() != TrackStatus.APPROVED || !isVisibleTo(track, viewerId)) {
      throw notFound();
    }

    return trackMapper.toPublicDetails(track);
  }

  private boolean isVisibleTo(Track track, long viewerId) {
    return trackLikeRepository.existsByTrackIdAndUserId(track.getId(), viewerId)
        || profileAccessResolver.resolve(viewerId, track.getOwner()).showsDetails();
  }

  private static ResponseStatusException notFound() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Track not found");
  }
}
