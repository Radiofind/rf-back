package com.radiofind.profile.followers;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.security.CustomUserDetails;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me/followers")
@RequiredArgsConstructor
public class FollowersController {

  private final FollowersService followersService;

  @GetMapping
  public PageResponse<FollowerResponse> getFollowers(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @RequestParam(required = false) @Size(max = 150) String search,
      @RequestParam(defaultValue = "FOLLOWED") FollowersSort sort,
      @RequestParam(defaultValue = "DESC") Sort.Direction direction,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
    return followersService.getFollowers(userDetails, new FollowersQuery(search, sort, direction, page, size));
  }
}
