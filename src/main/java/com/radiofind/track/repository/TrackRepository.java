package com.radiofind.track.repository;

import com.radiofind.track.entity.Track;
import com.radiofind.track.entity.TrackStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrackRepository extends JpaRepository<Track, Long>, JpaSpecificationExecutor<Track> {

  @Override
  @EntityGraph(attributePaths = "owner")
  Page<Track> findAll(Specification<Track> spec, Pageable pageable);

  long countByOwnerId(Long ownerId);

  long countByOwnerIdAndStatus(Long ownerId, TrackStatus status);

  long countByStatus(TrackStatus status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT t FROM Track t WHERE t.id = :trackId")
  Optional<Track> findForDecision(@Param("trackId") long trackId);

  @Query("SELECT COALESCE(SUM(t.likesCount), 0) FROM Track t WHERE t.owner.id = :ownerId")
  long sumLikesOfOwner(@Param("ownerId") Long ownerId);

  @Query("SELECT COALESCE(SUM(t.likesCount), 0) FROM Track t WHERE t.owner.id = :ownerId AND t.status = :status")
  long sumLikesOfOwnerInStatus(@Param("ownerId") long ownerId, @Param("status") TrackStatus status);

  List<Track> findAllByOwnerId(Long ownerId);

  Optional<Track> findByIdAndOwnerId(Long id, Long ownerId);

  @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(:ownerId)", nativeQuery = true)
  int lockUploadsOf(@Param("ownerId") long ownerId);

  @Modifying
  @Query("UPDATE Track t SET t.playsCount = t.playsCount + 1 WHERE t.id = :trackId")
  int incrementPlays(@Param("trackId") long trackId);

  @Modifying
  @Query("UPDATE Track t SET t.likesCount = t.likesCount + 1 WHERE t.id = :trackId")
  int incrementLikes(@Param("trackId") long trackId);

  @Modifying
  @Query("UPDATE Track t SET t.likesCount = t.likesCount - 1 WHERE t.id = :trackId AND t.likesCount > 0")
  int decrementLikes(@Param("trackId") long trackId);

  @Modifying
  @Query("""
      UPDATE Track t SET t.likesCount = t.likesCount - 1
      WHERE t.likesCount > 0 AND t.id IN (SELECT l.track.id FROM TrackLike l WHERE l.user.id = :userId)""")
  int decrementLikesOfTracksLikedBy(@Param("userId") long userId);
}
