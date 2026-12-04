package com.radiofind.moderation.report;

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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModerationReportController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class ModerationReportControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ModerationReportService moderationReportService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private CustomUserDetailsService userDetailsService;

  @Test
  void moderatorDismissesReport() throws Exception {
    CustomUserDetails moderator =
        new CustomUserDetails(User.builder().id(3L).email("mod@example.com").role(Role.ADMIN).build());

    mockMvc.perform(post("/api/admin/reports/5/dismiss").with(user(moderator)))
        .andExpect(status().isNoContent());

    verify(moderationReportService).dismiss(5L);
  }

  @Test
  void regularUserCannotDismissReports() throws Exception {
    CustomUserDetails ada =
        new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());

    mockMvc.perform(post("/api/admin/reports/5/dismiss").with(user(ada)))
        .andExpect(status().isForbidden());

    verifyNoInteractions(moderationReportService);
  }
}
