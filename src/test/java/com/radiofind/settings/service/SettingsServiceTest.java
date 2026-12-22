package com.radiofind.settings.service;

import com.radiofind.notification.entity.NotificationCategory;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.settings.dto.NotificationSettingsResponse;
import com.radiofind.settings.dto.UpdateNotificationSettingsRequest;
import com.radiofind.settings.dto.GeneralSettingsResponse;
import com.radiofind.settings.dto.UpdateGeneralSettingsRequest;
import com.radiofind.settings.entity.AccentColor;
import com.radiofind.settings.entity.AudioQuality;
import com.radiofind.settings.entity.Language;
import com.radiofind.settings.entity.ProfileVisibility;
import com.radiofind.settings.entity.UserSettings;
import com.radiofind.settings.repository.UserSettingsRepository;
import com.radiofind.user.entity.User;
import com.radiofind.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SettingsServiceTest {

  private static final long USER_ID = 7L;

  private UserSettingsRepository userSettingsRepository;

  private UserRepository userRepository;

  private SettingsService settingsService;

  private final User user = User.builder().id(USER_ID).email("ada@example.com").build();

  private final CustomUserDetails userDetails = new CustomUserDetails(user);

  @BeforeEach
  void setUp() {
    userSettingsRepository = mock(UserSettingsRepository.class);
    userRepository = mock(UserRepository.class);
    settingsService = new SettingsService(userSettingsRepository, userRepository);

    when(userSettingsRepository.save(any(UserSettings.class))).thenAnswer(invocation -> invocation.getArgument(0));
  }

  private UpdateGeneralSettingsRequest request() {
    return UpdateGeneralSettingsRequest.builder()
        .language(Language.DE)
        .radioMode(false)
        .profileVisibility(ProfileVisibility.ONLY_ME)
        .allowDownloads(false)
        .audioQuality(AudioQuality.LOW)
        .accentColor(AccentColor.OCEAN)
        .build();
  }

  @Test
  void returnsDefaultsWhenUserHasNoSettings() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

    GeneralSettingsResponse response = settingsService.getGeneralSettings(userDetails);

    assertEquals(GeneralSettingsResponse.builder()
        .language(Language.EN)
        .radioMode(true)
        .profileVisibility(ProfileVisibility.EVERYONE)
        .allowDownloads(true)
        .audioQuality(AudioQuality.HIGH)
        .accentColor(AccentColor.VIOLET)
        .build(), response);
    verify(userSettingsRepository, never()).save(any(UserSettings.class));
  }

  @Test
  void returnsStoredSettings() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(UserSettings.builder()
        .user(user)
        .language(Language.FR)
        .radioMode(false)
        .profileVisibility(ProfileVisibility.FOLLOWERS)
        .allowDownloads(false)
        .audioQuality(AudioQuality.NORMAL)
        .accentColor(AccentColor.PLUM)
        .build()));

    GeneralSettingsResponse response = settingsService.getGeneralSettings(userDetails);

    assertEquals(Language.FR, response.getLanguage());
    assertEquals(false, response.isRadioMode());
    assertEquals(ProfileVisibility.FOLLOWERS, response.getProfileVisibility());
    assertFalse(response.isAllowDownloads());
    assertEquals(AudioQuality.NORMAL, response.getAudioQuality());
    assertEquals(AccentColor.PLUM, response.getAccentColor());
  }

  @Test
  void createsSettingsForTheCurrentUserOnFirstUpdate() {
    User userReference = User.builder().id(USER_ID).build();
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
    when(userRepository.getReferenceById(USER_ID)).thenReturn(userReference);

    GeneralSettingsResponse response = settingsService.updateGeneralSettings(userDetails, request());

    ArgumentCaptor<UserSettings> saved = ArgumentCaptor.forClass(UserSettings.class);
    verify(userSettingsRepository).save(saved.capture());

    assertSame(userReference, saved.getValue().getUser());
    assertEquals(Language.DE, response.getLanguage());
    assertEquals(false, response.isRadioMode());
    assertEquals(ProfileVisibility.ONLY_ME, response.getProfileVisibility());
    assertFalse(response.isAllowDownloads());
    assertEquals(AudioQuality.LOW, response.getAudioQuality());
    assertEquals(AccentColor.OCEAN, response.getAccentColor());
  }

  @Test
  void updatesExistingSettingsInPlace() {
    UserSettings existing = UserSettings.builder().id(3L).user(user).build();
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existing));

    settingsService.updateGeneralSettings(userDetails, request());

    verify(userSettingsRepository).save(existing);
    verify(userRepository, never()).getReferenceById(any());
    assertEquals(3L, existing.getId());
    assertEquals(Language.DE, existing.getLanguage());
    assertFalse(existing.isAllowDownloads());
    assertEquals(AccentColor.OCEAN, existing.getAccentColor());
  }

  @Test
  void disabledCategoryIsNotReceived() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(UserSettings.builder()
        .likeNotifications(false)
        .build()));

    boolean receives = settingsService.receives(USER_ID, NotificationCategory.LIKES);

    assertFalse(receives);
  }

  @Test
  void moderationIsReceivedEvenWithEveryCategoryDisabled() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(UserSettings.builder()
        .trackUpdateNotifications(false)
        .radioUpdateNotifications(false)
        .likeNotifications(false)
        .build()));

    boolean receives = settingsService.receives(USER_ID, NotificationCategory.MODERATION);

    assertTrue(receives);
  }

  @Test
  void updatesNotificationCategories() {
    UserSettings existing = UserSettings.builder().id(3L).user(user).build();
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existing));

    NotificationSettingsResponse response = settingsService.updateNotificationSettings(
        userDetails, new UpdateNotificationSettingsRequest(false, true, false));

    assertEquals(new NotificationSettingsResponse(false, true, false), response);
  }

  @Test
  void profileOfUserWhoNeverSavedSettingsIsVisibleToEveryone() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

    assertEquals(ProfileVisibility.EVERYONE, settingsService.profileVisibilityOf(USER_ID));
  }

  @Test
  void profileVisibilityIsTheOneTheUserSaved() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(UserSettings.builder()
        .profileVisibility(ProfileVisibility.FOLLOWERS)
        .build()));

    assertEquals(ProfileVisibility.FOLLOWERS, settingsService.profileVisibilityOf(USER_ID));
  }

  @Test
  void profilesOfUsersWhoNeverSavedSettingsAreVisibleToEveryoneInAList() {
    when(userSettingsRepository.findByUserIdIn(List.of(1L, 2L))).thenReturn(List.of(UserSettings.builder()
        .user(User.builder().id(1L).build())
        .profileVisibility(ProfileVisibility.FOLLOWERS)
        .build()));

    Map<Long, ProfileVisibility> visibilities = settingsService.profileVisibilitiesOf(List.of(1L, 2L));

    assertEquals(Map.of(1L, ProfileVisibility.FOLLOWERS, 2L, ProfileVisibility.EVERYONE), visibilities);
  }

  @Test
  void userWhoNeverSavedSettingsAllowsDownloads() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

    assertTrue(settingsService.allowsDownloads(USER_ID));
  }

  @Test
  void userWhoTurnedDownloadsOffDoesNotAllowThem() {
    when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(UserSettings.builder()
        .allowDownloads(false)
        .build()));

    assertFalse(settingsService.allowsDownloads(USER_ID));
  }

  @Test
  void onlyUsersWhoDidNotTurnDownloadsOffAllowThemInAList() {
    when(userSettingsRepository.findByUserIdIn(List.of(1L, 2L, 3L))).thenReturn(List.of(
        UserSettings.builder().user(User.builder().id(1L).build()).allowDownloads(false).build(),
        UserSettings.builder().user(User.builder().id(2L).build()).allowDownloads(true).build()));

    Set<Long> allowing = settingsService.usersAllowingDownloads(List.of(1L, 2L, 3L));

    assertEquals(Set.of(2L, 3L), allowing);
  }
}
