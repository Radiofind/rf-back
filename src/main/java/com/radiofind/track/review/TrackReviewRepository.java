package com.radiofind.track.review;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TrackReviewRepository extends JpaRepository<TrackReview, Long> {

  @EntityGraph(attributePaths = "reviewer")
  Optional<TrackReview> findFirstByTrackIdOrderByCreatedAtDescIdDesc(Long trackId);

  Optional<TrackReview> findFirstByTrackIdAndDecisionOrderByCreatedAtDescIdDesc(Long trackId, ReviewDecision decision);

  @Modifying
  @Query("DELETE FROM TrackReview r WHERE r.track.id = :trackId")
  int deleteByTrackId(@Param("trackId") long trackId);

  @Modifying
  @Query("UPDATE TrackReview r SET r.reviewer = null WHERE r.reviewer.id = :reviewerId")
  int forgetReviewer(@Param("reviewerId") long reviewerId);
}
