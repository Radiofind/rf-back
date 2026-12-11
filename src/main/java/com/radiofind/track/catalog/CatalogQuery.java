package com.radiofind.track.catalog;

import org.springframework.data.domain.Sort;

public record CatalogQuery(
    String search,
    CatalogSort sort,
    Sort.Direction direction,
    int page,
    int size) {
}
