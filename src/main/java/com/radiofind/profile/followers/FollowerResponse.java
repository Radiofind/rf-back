package com.radiofind.profile.followers;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FollowerResponse(
    UUID publicId,
    String displayName,
    String avatarUrl,
    String shortDescription,
    List<String> genres,
    Instant followedAt,
    boolean following,
    boolean canFollow) {
}
