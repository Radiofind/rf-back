package com.radiofind.profile.followers;

import com.radiofind.artist.entity.ArtistProfile;
import com.radiofind.common.dto.PageResponse;
import com.radiofind.common.persistence.LikePattern;
import com.radiofind.follow.entity.Follow;
import com.radiofind.follow.repository.FollowRepository;
import com.radiofind.profile.access.ProfileAccessResolver;
import com.radiofind.profile.access.ProfileViewing;
import com.radiofind.profile.service.DisplayName;
import com.radiofind.profile.service.ProfileAvatars;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FollowersService {

  private final FollowRepository followRepository;

  private final ProfileAccessResolver profileAccessResolver;

  private final ProfileAvatars profileAvatars;

  @Transactional(readOnly = true)
  public PageResponse<FollowerResponse> getFollowers(CustomUserDetails followee, FollowersQuery query) {
    long followeeId = followee.getUser().getId();
    Page<Follow> follows = followRepository.findFollowers(
        followeeId,
        LikePattern.containingIgnoreCase(Objects.requireNonNullElse(query.search(), "")),
        LikePattern.ESCAPE,
        PageRequest.of(query.page(), query.size(), query.sort().toSort(query.direction())));
    Map<Long, ProfileViewing> viewings = profileAccessResolver.resolveAll(
        followeeId,
        follows.map(Follow::getFollower).toList());

    return PageResponse.of(follows, follow -> toResponse(follow, viewings.get(follow.getFollower().getId())));
  }

  private FollowerResponse toResponse(Follow follow, ProfileViewing viewing) {
    User follower = follow.getFollower();
    ArtistProfile artistProfile = viewing.showsDetails() ? follower.getArtistProfile() : null;

    return new FollowerResponse(
        follower.getPublicId(),
        DisplayName.of(follower),
        profileAvatars.urlOf(follower, viewing),
        artistProfile != null ? artistProfile.getShortDescription() : null,
        artistProfile != null ? List.copyOf(artistProfile.getMainGenres()) : List.of(),
        follow.getCreatedAt(),
        viewing.following(),
        viewing.offersFollowing());
  }
}
