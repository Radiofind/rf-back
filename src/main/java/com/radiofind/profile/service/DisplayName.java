package com.radiofind.profile.service;

import com.radiofind.user.entity.User;

public final class DisplayName {

  private DisplayName() {
  }

  public static String of(User user) {
    return user.getName().trim() + " " + user.getSurname().trim().charAt(0) + ".";
  }
}
