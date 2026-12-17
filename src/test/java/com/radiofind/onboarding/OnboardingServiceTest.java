package com.radiofind.onboarding;

import com.radiofind.artist.entity.ArtistProfile;
import com.radiofind.artist.entity.ArtistType;
import com.radiofind.genre.service.GenreCatalog;
import com.radiofind.user.entity.AccountType;
import com.radiofind.user.entity.User;
import com.radiofind.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OnboardingServiceTest {

  @Test
  void listenerIsOnboardedWithAccountTypeAndMainGenres() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    User user = User.builder().id(7L).onboardingCompleted(false)
        .artistProfile(ArtistProfile.builder().build()).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);
    when(genreCatalog.isTopLevelGroup("ROCK")).thenReturn(true);

    new OnboardingService(userRepository, genreCatalog)
        .complete(7L, new OnboardingRequest(AccountType.LISTENER, List.of("JAZZ", "ROCK"), null));

    assertEquals(AccountType.LISTENER, user.getAccountType());
    assertEquals(List.of("JAZZ", "ROCK"), user.getArtistProfile().getMainGenres());
    assertTrue(user.isOnboardingCompleted());
  }

  @Test
  void repeatedGenreIsStoredOnce() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    User user = User.builder().id(7L).onboardingCompleted(false)
        .artistProfile(ArtistProfile.builder().build()).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);

    new OnboardingService(userRepository, genreCatalog)
        .complete(7L, new OnboardingRequest(AccountType.LISTENER, List.of("JAZZ", "JAZZ"), null));

    assertEquals(List.of("JAZZ"), user.getArtistProfile().getMainGenres());
  }

  @Test
  void musicianArtistInformationIsWrittenToTheArtistProfile() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    ArtistProfile artistProfile = ArtistProfile.builder().type(ArtistType.ARTIST).build();
    User user = User.builder().id(7L).onboardingCompleted(false).artistProfile(artistProfile).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);

    new OnboardingService(userRepository, genreCatalog).complete(7L, new OnboardingRequest(
        AccountType.MUSICIAN,
        List.of("JAZZ"),
        new ArtistInformation(ArtistType.BAND, " The Engines ", "Analytical engine band")));

    assertEquals(AccountType.MUSICIAN, user.getAccountType());
    assertEquals(ArtistType.BAND, artistProfile.getType());
    assertEquals("The Engines", artistProfile.getArtistName());
    assertEquals("Analytical engine band", artistProfile.getDescription());
  }

  @Test
  void musicianWithoutChosenTypeIsAnArtistWithoutBlankDetails() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    ArtistProfile artistProfile = ArtistProfile.builder().type(ArtistType.BAND).build();
    User user = User.builder().id(7L).onboardingCompleted(false).artistProfile(artistProfile).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);

    new OnboardingService(userRepository, genreCatalog).complete(7L, new OnboardingRequest(
        AccountType.MUSICIAN, List.of("JAZZ"), new ArtistInformation(null, "  ", "")));

    assertEquals(ArtistType.ARTIST, artistProfile.getType());
    assertNull(artistProfile.getArtistName());
    assertNull(artistProfile.getDescription());
  }

  @Test
  void unknownGenreIsRejectedAndNothingIsStored() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    User user = User.builder().id(7L).onboardingCompleted(false)
        .artistProfile(ArtistProfile.builder().build()).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);
    OnboardingService onboardingService = new OnboardingService(userRepository, genreCatalog);
    OnboardingRequest request = new OnboardingRequest(AccountType.LISTENER, List.of("JAZZ", "DEEP_HOUSE"), null);

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class, () -> onboardingService.complete(7L, request));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    assertFalse(user.isOnboardingCompleted());
    assertTrue(user.getArtistProfile().getMainGenres().isEmpty());
  }

  @Test
  void listenerWithArtistInformationIsRejected() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    User user = User.builder().id(7L).onboardingCompleted(false)
        .artistProfile(ArtistProfile.builder().build()).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    when(genreCatalog.isTopLevelGroup("JAZZ")).thenReturn(true);
    OnboardingService onboardingService = new OnboardingService(userRepository, genreCatalog);
    OnboardingRequest request = new OnboardingRequest(
        AccountType.LISTENER, List.of("JAZZ"), new ArtistInformation(ArtistType.BAND, "The Engines", null));

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class, () -> onboardingService.complete(7L, request));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    assertFalse(user.isOnboardingCompleted());
  }

  @Test
  void completedOnboardingCannotBeRepeated() {
    UserRepository userRepository = mock(UserRepository.class);
    GenreCatalog genreCatalog = mock(GenreCatalog.class);
    User user = User.builder().id(7L).onboardingCompleted(true).accountType(AccountType.LISTENER).build();
    when(userRepository.findById(7L)).thenReturn(Optional.of(user));
    OnboardingService onboardingService = new OnboardingService(userRepository, genreCatalog);
    OnboardingRequest request = new OnboardingRequest(AccountType.MUSICIAN, List.of("JAZZ"), null);

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class, () -> onboardingService.complete(7L, request));

    assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    assertEquals(AccountType.LISTENER, user.getAccountType());
  }
}
