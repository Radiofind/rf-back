package com.radiofind.follow.repository;

import com.radiofind.follow.entity.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.Set;

public interface FollowRepository extends JpaRepository<Follow, Long> {

  String FOLLOWER_NAME = "LOWER(TRIM(u.name))";

  String FOLLOWERS_FILTER = " WHERE f.followee.id = :followeeId AND " + FOLLOWER_NAME
      + " LIKE :pattern ESCAPE :escape";

  @Modifying
  @Query(value = """
      INSERT INTO user_follows (follower_id, followee_id, created_at)
      VALUES (:followerId, :followeeId, :createdAt)
      ON CONFLICT (follower_id, followee_id) DO NOTHING""", nativeQuery = true)
  int insertIfAbsent(
      @Param("followerId") long followerId,
      @Param("followeeId") long followeeId,
      @Param("createdAt") Instant createdAt);

  @Modifying
  @Query("DELETE FROM Follow f WHERE f.follower.id = :followerId AND f.followee.id = :followeeId")
  int deleteByPair(@Param("followerId") long followerId, @Param("followeeId") long followeeId);

  @Query("""
      SELECT COUNT(f) > 0 FROM Follow f
      WHERE f.follower.id = :followerId AND f.followee.id = :followeeId""")
  boolean existsByPair(@Param("followerId") long followerId, @Param("followeeId") long followeeId);

  @Query(
      value = "SELECT f FROM Follow f JOIN FETCH f.follower u LEFT JOIN FETCH u.artistProfile a"
          + FOLLOWERS_FILTER,
      countQuery = "SELECT COUNT(f) FROM Follow f JOIN f.follower u"
          + FOLLOWERS_FILTER)
  Page<Follow> findFollowers(
      @Param("followeeId") long followeeId,
      @Param("pattern") String pattern,
      @Param("escape") char escape,
      Pageable pageable);

  @Query("""
      SELECT f.followee.id FROM Follow f
      WHERE f.follower.id = :followerId AND f.followee.id IN :followeeIds""")
  Set<Long> findFolloweeIdsAmong(
      @Param("followerId") long followerId,
      @Param("followeeIds") Collection<Long> followeeIds);

  @Query("SELECT COUNT(f) FROM Follow f WHERE f.followee.id = :followeeId")
  long countFollowers(@Param("followeeId") Long followeeId);

  @Modifying
  @Query("DELETE FROM Follow f WHERE f.follower.id = :userId OR f.followee.id = :userId")
  int deleteByUserId(@Param("userId") long userId);
}
