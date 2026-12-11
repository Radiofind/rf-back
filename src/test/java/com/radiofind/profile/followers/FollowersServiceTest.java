package com.radiofind.profile.followers;

import com.radiofind.artist.entity.ArtistProfile;
import com.radiofind.common.dto.PageResponse;
import com.radiofind.follow.entity.Follow;
import com.radiofind.follow.repository.FollowRepository;
import com.radiofind.profile.access.ProfileAccess;
import com.radiofind.profile.access.ProfileAccessResolver;
import com.radiofind.profile.access.ProfileViewing;
import com.radiofind.profile.service.ProfileAvatars;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FollowersServiceTest {

  private static final UUID PUBLIC_ID = UUID.fromString("6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f");

  @Mock
  private FollowRepository followRepository;

  @Mock
  private ProfileAccessResolver profileAccessResolver;

  @Mock
  private ProfileAvatars profileAvatars;

  @InjectMocks
  private FollowersService followersService;

  @Test
  void onlyFollowersOfTheSignedInUserAreSearchedPagedAndSorted() {
    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    when(followRepository.findFollowers(eq(7L), eq("%neon%"), eq('\\'), pageable.capture()))
        .thenReturn(new PageImpl<>(List.of()));

    followersService.getFollowers(
        new CustomUserDetails(User.builder().id(7L).build()),
        new FollowersQuery(" Neon ", FollowersSort.FOLLOWED, Sort.Direction.ASC, 2, 20));

    assertEquals(2, pageable.getValue().getPageNumber());
    assertEquals(20, pageable.getValue().getPageSize());
    assertEquals(Sort.Direction.ASC, pageable.getValue().getSort().getOrderFor("createdAt").getDirection());
  }

  @Test
  void everyFollowerMatchesWhenNothingIsSearched() {
    when(followRepository.findFollowers(eq(7L), eq("%%"), anyChar(), any()))
        .thenReturn(new PageImpl<>(List.of()));

    PageResponse<FollowerResponse> followers = followersService.getFollowers(
        new CustomUserDetails(User.builder().id(7L).build()),
        new FollowersQuery(null, FollowersSort.FOLLOWED, Sort.Direction.DESC, 0, 10));

    assertEquals(0, followers.totalElements());
  }

  @Test
  void followerWithAFullProfileShowsDescriptionGenresAvatarAndSince() {
    User follower = User.builder().id(1L).publicId(PUBLIC_ID).name("Ada").surname("Lovelace")
        .artistProfile(ArtistProfile.builder().artistName("The Engines").shortDescription("Analytical soundscapes")
            .mainGenres(List.of("AMBIENT", "TECHNO")).build())
        .build();
    ProfileViewing viewing = new ProfileViewing(ProfileAccess.FULL, false, true);
    when(followRepository.findFollowers(anyLong(), anyString(), anyChar(), any()))
        .thenReturn(new PageImpl<>(List.of(Follow.builder().follower(follower)
            .createdAt(Instant.parse("2026-03-10T08:00:00Z")).build())));
    when(profileAccessResolver.resolveAll(7L, List.of(follower))).thenReturn(Map.of(1L, viewing));
    when(profileAvatars.urlOf(follower, viewing)).thenReturn("/api/users/6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f/avatar");

    FollowerResponse response = followersService.getFollowers(
        new CustomUserDetails(User.builder().id(7L).build()),
        new FollowersQuery(null, FollowersSort.FOLLOWED, Sort.Direction.DESC, 0, 10)).items().getFirst();

    assertEquals(new FollowerResponse(
        PUBLIC_ID,
        "Ada L.",
        "/api/users/6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f/avatar",
        "Analytical soundscapes",
        List.of("AMBIENT", "TECHNO"),
        Instant.parse("2026-03-10T08:00:00Z"),
        true,
        true), response);
  }

  @Test
  void followerWithARestrictedProfileShowsNeitherDescriptionNorGenres() {
    User follower = User.builder().id(1L).publicId(PUBLIC_ID).name("Ada").surname("Lovelace")
        .artistProfile(ArtistProfile.builder().shortDescription("Analytical soundscapes")
            .mainGenres(List.of("AMBIENT")).build())
        .build();
    when(followRepository.findFollowers(anyLong(), anyString(), anyChar(), any()))
        .thenReturn(new PageImpl<>(List.of(Follow.builder().follower(follower)
            .createdAt(Instant.parse("2026-03-10T08:00:00Z")).build())));
    when(profileAccessResolver.resolveAll(7L, List.of(follower)))
        .thenReturn(Map.of(1L, new ProfileViewing(ProfileAccess.RESTRICTED, false, false)));

    FollowerResponse response = followersService.getFollowers(
        new CustomUserDetails(User.builder().id(7L).build()),
        new FollowersQuery(null, FollowersSort.FOLLOWED, Sort.Direction.DESC, 0, 10)).items().getFirst();

    assertNull(response.shortDescription());
    assertTrue(response.genres().isEmpty());
    assertFalse(response.following());
    assertTrue(response.canFollow());
  }
}
