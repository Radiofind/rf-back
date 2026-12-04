package com.radiofind.moderation.track;

import org.springframework.data.domain.Sort;

public enum ModerationTrackSort {
  TITLE("title"),
  ARTIST("artistName"),
  DURATION("durationSeconds"),
  UPLOADED("createdAt");

  private final String property;

  ModerationTrackSort(String property) {
    this.property = property;
  }

  public Sort toSort(Sort.Direction direction) {
    Sort.Order order = new Sort.Order(direction, property).nullsLast();

    return Sort.by(this == TITLE || this == ARTIST ? order.ignoreCase() : order, Sort.Order.desc("id"));
  }
}
