package com.radiofind.profile.service;

import com.radiofind.profile.access.ProfileAccess;
import com.radiofind.profile.access.ProfileViewing;
import com.radiofind.storage.service.AvatarFiles;
import com.radiofind.storage.service.AvatarImage;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileAvatarsTest {

  private static final UUID PUBLIC_ID = UUID.fromString("6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f");

  @Mock
  private AvatarFiles avatarFiles;

  @InjectMocks
  private ProfileAvatars profileAvatars;

  @Test
  void avatarOfAHiddenProfileHasNoUrl() {
    User owner = User.builder().publicId(PUBLIC_ID).avatarFileName("avatar.png").build();

    String url = profileAvatars.urlOf(owner, new ProfileViewing(ProfileAccess.HIDDEN, false, false));

    assertNull(url);
    verifyNoInteractions(avatarFiles);
  }

  @Test
  void avatarOfARestrictedProfileIsLinked() {
    User owner = User.builder().publicId(PUBLIC_ID).avatarFileName("avatar.png").build();
    when(avatarFiles.find("avatar.png"))
        .thenReturn(Optional.of(new AvatarImage(new ByteArrayResource(new byte[0]), MediaType.IMAGE_PNG)));

    String url = profileAvatars.urlOf(owner, new ProfileViewing(ProfileAccess.RESTRICTED, false, false));

    assertEquals("/api/users/6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f/avatar", url);
  }

  @Test
  void profileWithoutAnAvatarFileHasNoUrl() {
    User owner = User.builder().publicId(PUBLIC_ID).avatarFileName("lost.png").build();
    when(avatarFiles.find("lost.png")).thenReturn(Optional.empty());

    String url = profileAvatars.urlOf(owner, new ProfileViewing(ProfileAccess.FULL, false, true));

    assertNull(url);
  }
}
