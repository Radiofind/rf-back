package com.radiofind.track.details;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackDetailsResponse;
import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import com.radiofind.track.repository.TrackRepository;
import com.radiofind.track.service.TrackMapper;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListenerTrackDetailsServiceTest {

  @Mock
  private TrackRepository trackRepository;

  @Test
  void ownTrackShowsTheUploadersNameInAnyStatus() {
    ListenerTrackDetailsService service = new ListenerTrackDetailsService(trackRepository, new TrackMapper());
    User ada = User.builder().id(7L).name("Ada").surname("Lovelace").build();
    when(trackRepository.findById(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).owner(ada).status(TrackStatus.PENDING_REVIEW).build()));

    TrackDetailsResponse details = service.getDetails(new CustomUserDetails(ada), 42L);

    assertEquals("Ada Lovelace", details.uploadedBy());
  }

  @Test
  void publishedTrackOfAnotherUserHidesTheUploadersRealName() {
    ListenerTrackDetailsService service = new ListenerTrackDetailsService(trackRepository, new TrackMapper());
    User owner = User.builder().id(8L).name("Linus").surname("Torvalds").build();
    when(trackRepository.findById(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).owner(owner).status(TrackStatus.APPROVED).build()));

    TrackDetailsResponse details = service.getDetails(new CustomUserDetails(User.builder().id(7L).build()), 42L);

    assertEquals(42L, details.id());
    assertNull(details.uploadedBy());
  }

  @ParameterizedTest
  @EnumSource(value = TrackStatus.class, names = { "DRAFT", "PENDING_REVIEW", "REJECTED" })
  void unpublishedTrackOfAnotherUserIsNotFound(TrackStatus status) {
    ListenerTrackDetailsService service = new ListenerTrackDetailsService(trackRepository, new TrackMapper());
    when(trackRepository.findById(42L))
        .thenReturn(Optional.of(Track.builder().id(42L).owner(User.builder().id(8L).build()).status(status).build()));

    ResponseStatusException error = assertThrows(ResponseStatusException.class,
        () -> service.getDetails(new CustomUserDetails(User.builder().id(7L).build()), 42L));

    assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
  }
}
