package com.radiofind.moderation.track;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.entity.TrackStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tracks")
@RequiredArgsConstructor
public class ModerationTrackController {

  private final ModerationTrackService moderationTrackService;

  private final TrackDecisionService trackDecisionService;

  @GetMapping
  public PageResponse<ModerationTrackResponse> getTracks(
      @RequestParam(required = false) TrackStatus status,
      @RequestParam(required = false) @Size(max = 150) String search,
      @RequestParam(required = false) @Size(max = 100) String genre,
      @RequestParam(defaultValue = "UPLOADED") ModerationTrackSort sort,
      @RequestParam(defaultValue = "DESC") Sort.Direction direction,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
    return moderationTrackService.getTracks(
        new ModerationTrackQuery(status, search, genre, sort, direction, page, size));
  }

  @GetMapping("/overview")
  public ModerationOverviewResponse getOverview() {
    return moderationTrackService.getOverview();
  }

  @GetMapping("/{trackId}")
  public ModerationTrackDetailsResponse getDetails(@PathVariable Long trackId) {
    return moderationTrackService.getDetails(trackId);
  }

  @PostMapping("/{trackId}/approve")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void approve(
      @AuthenticationPrincipal CustomUserDetails reviewer,
      @PathVariable Long trackId,
      @Valid @RequestBody ApproveTrackRequest request) {
    trackDecisionService.approve(reviewer, trackId, request);
  }

  @PostMapping("/{trackId}/reject")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void reject(
      @AuthenticationPrincipal CustomUserDetails reviewer,
      @PathVariable Long trackId,
      @Valid @RequestBody RejectTrackRequest request) {
    trackDecisionService.reject(reviewer, trackId, request);
  }
}
