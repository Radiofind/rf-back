package com.radiofind.track.library;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackDetailsResponse;
import com.radiofind.track.download.TrackDownloadPermissions;
import com.radiofind.track.dto.TrackResponse;
import com.radiofind.track.entity.TrackLike;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.repository.TrackLikeRepository;
import com.radiofind.track.service.AudioStreamTokens;
import com.radiofind.track.service.TrackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class LibraryService {

  private final TrackLikeRepository trackLikeRepository;

  private final TrackMapper trackMapper;

  private final AudioStreamTokens audioStreamTokens;

  private final TrackDownloadPermissions trackDownloadPermissions;

  @Transactional(readOnly = true)
  public PageResponse<TrackResponse> getLibrary(CustomUserDetails userDetails, LibraryQuery query) {
    long userId = userDetails.getUser().getId();
    Specification<TrackLike> filter = Specification.allOf(
        LibrarySpecifications.likedBy(userId),
        LibrarySpecifications.published(),
        LibrarySpecifications.titleOrArtistContains(query.search()));
    Page<TrackLike> likes = trackLikeRepository.findAll(
        filter,
        PageRequest.of(query.page(), query.size(), query.sort().toSort(query.direction())));
    Set<Long> downloadableTrackIds = trackDownloadPermissions.downloadableTrackIds(
        likes.map(TrackLike::getTrack).getContent(),
        userId);

    return PageResponse.of(
        likes,
        like -> toLibraryResponse(like, downloadableTrackIds.contains(like.getTrack().getId())));
  }

  private TrackResponse toLibraryResponse(TrackLike like, boolean downloadable) {
    long trackId = like.getTrack().getId();

    return trackMapper.toLibraryResponse(like, audioStreamTokens.issue(trackId, downloadable), downloadable);
  }

  @Transactional(readOnly = true)
  public TrackDetailsResponse getDetails(CustomUserDetails userDetails, Long trackId) {
    return trackLikeRepository.findLikedTrack(trackId, userDetails.getUser().getId(), TrackStatus.APPROVED)
        .map(trackMapper::toPublicDetails)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Track is not in your library"));
  }
}
