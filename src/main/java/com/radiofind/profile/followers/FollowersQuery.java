package com.radiofind.profile.followers;

import org.springframework.data.domain.Sort;

public record FollowersQuery(
    String search,
    FollowersSort sort,
    Sort.Direction direction,
    int page,
    int size) {
}
