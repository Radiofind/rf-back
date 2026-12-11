package com.radiofind.profile.access;

import com.radiofind.follow.repository.FollowRepository;
import com.radiofind.settings.entity.ProfileVisibility;
import com.radiofind.settings.service.SettingsService;
import com.radiofind.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileAccessResolver {

  private static final ProfileViewing OWN = new ProfileViewing(ProfileAccess.FULL, true, false);

  private final SettingsService settingsService;

  private final FollowRepository followRepository;

  public ProfileViewing resolve(long viewerId, User owner) {
    if (owner.getId() == viewerId) {
      return OWN;
    }

    boolean following = followRepository.existsByPair(viewerId, owner.getId());

    return othersViewing(settingsService.profileVisibilityOf(owner.getId()), following);
  }

  public Map<Long, ProfileViewing> resolveAll(long viewerId, Collection<User> owners) {
    if (owners.isEmpty()) {
      return Map.of();
    }

    List<Long> ownerIds = owners.stream().map(User::getId).distinct().toList();
    Set<Long> followed = followRepository.findFolloweeIdsAmong(viewerId, ownerIds);
    Map<Long, ProfileVisibility> visibilities = settingsService.profileVisibilitiesOf(ownerIds);

    return ownerIds.stream().collect(Collectors.toMap(
        Function.identity(),
        ownerId -> ownerId == viewerId
            ? OWN
            : othersViewing(visibilities.get(ownerId), followed.contains(ownerId))));
  }

  private static ProfileViewing othersViewing(ProfileVisibility visibility, boolean following) {
    return new ProfileViewing(ProfileAccessPolicy.resolve(visibility, following), false, following);
  }
}
