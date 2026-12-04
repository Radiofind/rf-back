package com.radiofind.moderation.track;

import com.radiofind.track.entity.TrackStatus;
import org.springframework.data.domain.Sort;

public record ModerationTrackQuery(
    TrackStatus status,
    String search,
    String genre,
    ModerationTrackSort sort,
    Sort.Direction direction,
    int page,
    int size) {
}
