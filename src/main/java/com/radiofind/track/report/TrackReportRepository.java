package com.radiofind.track.report;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TrackReportRepository extends JpaRepository<TrackReport, Long> {

  @Modifying
  @Query(value = """
      INSERT INTO track_reports (track_id, reporter_id, reason, comment, status, created_at)
      VALUES (:trackId, :reporterId, :reason, CAST(:comment AS VARCHAR), 'OPEN', :createdAt)
      ON CONFLICT (track_id, reporter_id) DO NOTHING""", nativeQuery = true)
  int insertIfAbsent(
      @Param("trackId") long trackId,
      @Param("reporterId") long reporterId,
      @Param("reason") String reason,
      @Param("comment") String comment,
      @Param("createdAt") Instant createdAt);

  @EntityGraph(attributePaths = { "track", "reporter", "reporter.artistProfile" })
  Page<TrackReport> findByStatus(TrackReportStatus status, Pageable pageable);

  long countByStatus(TrackReportStatus status);

  long countByTrackIdAndStatus(Long trackId, TrackReportStatus status);

  @EntityGraph(attributePaths = "reporter")
  List<TrackReport> findByTrackIdAndStatus(Long trackId, TrackReportStatus status);

  @Modifying
  @Query("DELETE FROM TrackReport r WHERE r.track.id = :trackId")
  int deleteByTrackId(@Param("trackId") long trackId);

  @Modifying
  @Query("DELETE FROM TrackReport r WHERE r.reporter.id = :reporterId")
  int deleteByReporterId(@Param("reporterId") long reporterId);
}
