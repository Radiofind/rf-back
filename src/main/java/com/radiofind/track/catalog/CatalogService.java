package com.radiofind.track.catalog;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.repository.TrackSpecifications;
import com.radiofind.track.service.TrackListing;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CatalogService {

  private final TrackRepository trackRepository;

  private final TrackListing trackListing;

  @Transactional(readOnly = true)
  public PageResponse<TrackResponse> getCatalog(CustomUserDetails listener, CatalogQuery query) {
    Specification<Track> published = Specification.allOf(
        TrackSpecifications.inStatus(TrackStatus.APPROVED),
        TrackSpecifications.titleOrArtistContains(query.search()));

    return trackListing.forListener(
        trackRepository.findAll(
            published,
            PageRequest.of(query.page(), query.size(), query.sort().toSort(query.direction()))),
        listener.getUser().getId());
  }
}
