package com.radiofind.track.catalog;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.service.TrackListing;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

  @Mock
  private TrackRepository trackRepository;

  @Mock
  private TrackListing trackListing;

  @InjectMocks
  private CatalogService catalogService;

  @Test
  void catalogIsListedForTheSignedInListener() {
    Page<Track> tracks = new PageImpl<>(List.of(Track.builder().id(42L).build()));
    PageResponse<TrackResponse> listed = new PageResponse<>(
        List.of(TrackResponse.builder().id(42L).liked(true).build()), 0, 10, 1, false);
    when(trackRepository.findAll(ArgumentMatchers.<Specification<Track>>any(), ArgumentMatchers.any(Pageable.class)))
        .thenReturn(tracks);
    when(trackListing.forListener(tracks, 7L)).thenReturn(listed);

    PageResponse<TrackResponse> catalog = catalogService.getCatalog(
        new CustomUserDetails(User.builder().id(7L).build()),
        new CatalogQuery(null, CatalogSort.UPLOADED, Sort.Direction.DESC, 0, 10));

    assertSame(listed, catalog);
  }

  @Test
  void catalogIsPagedAndSortedAsRequested() {
    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    when(trackRepository.findAll(ArgumentMatchers.<Specification<Track>>any(), pageable.capture()))
        .thenAnswer(invocation -> new PageImpl<>(List.of(), invocation.getArgument(1), 0));

    catalogService.getCatalog(
        new CustomUserDetails(User.builder().id(7L).build()),
        new CatalogQuery("neon", CatalogSort.PLAYS, Sort.Direction.ASC, 2, 20));

    assertEquals(2, pageable.getValue().getPageNumber());
    assertEquals(20, pageable.getValue().getPageSize());
    assertEquals(
        Sort.by(new Sort.Order(Sort.Direction.ASC, "playsCount").nullsLast(), Sort.Order.desc("id")),
        pageable.getValue().getSort());
  }
}
