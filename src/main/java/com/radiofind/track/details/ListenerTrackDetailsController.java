package com.radiofind.track.details;

import com.radiofind.security.CustomUserDetails;
import com.radiofind.track.dto.TrackDetailsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tracks/{trackId}/details")
@RequiredArgsConstructor
public class ListenerTrackDetailsController {

  private final ListenerTrackDetailsService listenerTrackDetailsService;

  @GetMapping
  public TrackDetailsResponse getDetails(
      @AuthenticationPrincipal CustomUserDetails viewer,
      @PathVariable Long trackId) {
    return listenerTrackDetailsService.getDetails(viewer, trackId);
  }
}
