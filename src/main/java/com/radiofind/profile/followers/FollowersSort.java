package com.radiofind.profile.followers;

import com.radiofind.follow.repository.FollowRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;

public enum FollowersSort {
  FOLLOWED,
  NAME;

  public Sort toSort(Sort.Direction direction) {
    Sort primary = this == NAME
        ? JpaSort.unsafe(direction, FollowRepository.FOLLOWER_NAME)
        : Sort.by(direction, "createdAt");

    return primary.and(Sort.by(Sort.Order.desc("id")));
  }
}
