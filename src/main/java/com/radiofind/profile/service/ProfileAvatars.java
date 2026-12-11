package com.radiofind.profile.service;

import com.radiofind.profile.access.ProfileViewing;
import com.radiofind.storage.service.AvatarFiles;
import com.radiofind.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileAvatars {

  private static final String AVATAR_URL = "/api/users/%s/avatar";

  private final AvatarFiles avatarFiles;

  public String urlOf(User owner, ProfileViewing viewing) {
    if (!viewing.showsAvatar() || avatarFiles.find(owner.getAvatarFileName()).isEmpty()) {
      return null;
    }

    return AVATAR_URL.formatted(owner.getPublicId());
  }
}
