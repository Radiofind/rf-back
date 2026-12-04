package com.radiofind.moderation.track;

import com.radiofind.config.SecurityConfig;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.security.CustomUserDetailsService;
import com.radiofind.security.JwtAuthenticationFilter;
import com.radiofind.security.JwtService;
import com.radiofind.track.review.RejectionReason;
import com.radiofind.user.entity.Role;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModerationTrackController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class ModerationTrackControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ModerationTrackService moderationTrackService;

  @MockitoBean
  private TrackDecisionService trackDecisionService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private CustomUserDetailsService userDetailsService;

  @Test
  void moderatorRejectsTrackWithReasonAndComment() throws Exception {
    CustomUserDetails moderator =
        new CustomUserDetails(User.builder().id(3L).email("mod@example.com").role(Role.ADMIN).build());

    mockMvc.perform(post("/api/admin/tracks/42/reject")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"reason\":\"COPYRIGHT\",\"comment\":\"Sample not cleared\"}")
            .with(user(moderator)))
        .andExpect(status().isNoContent());

    verify(trackDecisionService)
        .reject(moderator, 42L, new RejectTrackRequest(RejectionReason.COPYRIGHT, "Sample not cleared"));
  }

  @Test
  void rejectionWithoutCommentIsRefused() throws Exception {
    CustomUserDetails moderator =
        new CustomUserDetails(User.builder().id(3L).email("mod@example.com").role(Role.ADMIN).build());

    mockMvc.perform(post("/api/admin/tracks/42/reject")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"reason\":\"COPYRIGHT\",\"comment\":\" \"}")
            .with(user(moderator)))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(trackDecisionService);
  }

  @Test
  void regularUserCannotApproveTracks() throws Exception {
    CustomUserDetails ada =
        new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());

    mockMvc.perform(post("/api/admin/tracks/42/approve")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(user(ada)))
        .andExpect(status().isForbidden());

    verifyNoInteractions(trackDecisionService);
  }

  @Test
  void regularUserCannotListTracksForModeration() throws Exception {
    CustomUserDetails ada =
        new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());

    mockMvc.perform(get("/api/admin/tracks").with(user(ada)))
        .andExpect(status().isForbidden());
  }

  @Test
  void moderationRequiresAuthentication() throws Exception {
    mockMvc.perform(get("/api/admin/tracks/overview"))
        .andExpect(status().isUnauthorized());
  }
}
