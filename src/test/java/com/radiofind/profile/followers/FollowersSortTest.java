package com.radiofind.profile.followers;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowersSortTest {

  @Test
  void followersAreSortedByTheMomentTheyFollowed() {
    Sort sort = FollowersSort.FOLLOWED.toSort(Sort.Direction.ASC);

    assertEquals(Sort.Direction.ASC, sort.getOrderFor("createdAt").getDirection());
  }

  @Test
  void followersAreSortedByTheirFirstName() {
    Sort.Order order = FollowersSort.NAME.toSort(Sort.Direction.DESC).iterator().next();

    assertEquals("LOWER(TRIM(u.name))", order.getProperty());
    assertEquals(Sort.Direction.DESC, order.getDirection());
    assertTrue(((JpaSort.JpaOrder) order).isUnsafe());
  }

  @Test
  void equalValuesKeepTheLatestFollowFirst() {
    Sort sort = FollowersSort.NAME.toSort(Sort.Direction.ASC);

    assertEquals(Sort.Order.desc("id"), sort.getOrderFor("id"));
  }
}
