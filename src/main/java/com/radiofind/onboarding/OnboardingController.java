package com.radiofind.onboarding;

import com.radiofind.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

  private final OnboardingService onboardingService;

  @PutMapping
  public ResponseEntity<Void> complete(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @Valid @RequestBody OnboardingRequest request) {
    onboardingService.complete(userDetails.getUser().getId(), request);
    return ResponseEntity.noContent().build();
  }
}
