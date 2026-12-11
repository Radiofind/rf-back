package com.radiofind.profile.followers;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.config.SecurityConfig;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.security.CustomUserDetailsService;
import com.radiofind.security.JwtAuthenticationFilter;
import com.radiofind.security.JwtService;
import com.radiofind.user.entity.Role;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FollowersController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class FollowersControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private FollowersService followersService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private CustomUserDetailsService userDetailsService;

  @Test
  void followersAreSearchedAndSortedAsRequested() throws Exception {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());
    when(followersService.getFollowers(ada, new FollowersQuery("neon", FollowersSort.NAME, Sort.Direction.ASC, 1, 20)))
        .thenReturn(new PageResponse<>(
            List.of(new FollowerResponse(
                UUID.fromString("6f1c2b4e-3d5a-4c8e-9b7f-1a2b3c4d5e6f"), "Neon", null, null, List.of(), null, false, true)),
            1, 20, 21, false));

    mockMvc.perform(get("/api/users/me/followers")
            .param("search", "neon")
            .param("sort", "NAME")
            .param("direction", "ASC")
            .param("page", "1")
            .param("size", "20")
            .with(user(ada)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].displayName").value("Neon"))
        .andExpect(jsonPath("$.totalElements").value(21));
  }

  @Test
  void latestFollowersComeFirstByDefault() throws Exception {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());
    when(followersService.getFollowers(ada, new FollowersQuery(null, FollowersSort.FOLLOWED, Sort.Direction.DESC, 0, 10)))
        .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, false));

    mockMvc.perform(get("/api/users/me/followers").with(user(ada)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(0));
  }

  @Test
  void followersRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/users/me/followers")).andExpect(status().isUnauthorized());
  }
}
