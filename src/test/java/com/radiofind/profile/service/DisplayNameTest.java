package com.radiofind.profile.service;

import com.radiofind.artist.entity.ArtistProfile;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DisplayNameTest {

  @Test
  void personIsNamedByFirstNameAndSurnameInitial() {
    User user = User.builder().name(" Ada ").surname(" Lovelace").build();

    assertEquals("Ada L.", DisplayName.of(user));
  }

  @Test
  void artistNameDoesNotReplaceThePersonsName() {
    User user = User.builder()
        .name("Ada")
        .surname("Lovelace")
        .artistProfile(ArtistProfile.builder().artistName("Analytical Engine").build())
        .build();

    assertEquals("Ada L.", DisplayName.of(user));
  }
}
