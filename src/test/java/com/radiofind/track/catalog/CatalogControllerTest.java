package com.radiofind.track.catalog;

import com.radiofind.common.dto.PageResponse;
import com.radiofind.config.SecurityConfig;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.security.CustomUserDetailsService;
import com.radiofind.security.JwtAuthenticationFilter;
import com.radiofind.security.JwtService;
import com.radiofind.track.dto.TrackResponse;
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

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CatalogController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class CatalogControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CatalogService catalogService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private CustomUserDetailsService userDetailsService;

  @Test
  void catalogIsFilteredAndSortedAsRequested() throws Exception {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());
    when(catalogService.getCatalog(ada, new CatalogQuery("neon", CatalogSort.TITLE, Sort.Direction.ASC, 1, 20)))
        .thenReturn(new PageResponse<>(List.of(TrackResponse.builder().id(42L).build()), 1, 20, 21, false));

    mockMvc.perform(get("/api/tracks")
            .param("search", "neon")
            .param("sort", "TITLE")
            .param("direction", "ASC")
            .param("page", "1")
            .param("size", "20")
            .with(user(ada)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].id").value(42))
        .andExpect(jsonPath("$.totalElements").value(21));
  }

  @Test
  void catalogShowsTheLatestUploadsFirstByDefault() throws Exception {
    CustomUserDetails ada = new CustomUserDetails(User.builder().id(7L).email("ada@example.com").role(Role.USER).build());
    when(catalogService.getCatalog(ada, new CatalogQuery(null, CatalogSort.UPLOADED, Sort.Direction.DESC, 0, 10)))
        .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, false));

    mockMvc.perform(get("/api/tracks").with(user(ada)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(0));
  }

  @Test
  void catalogRequiresAuthentication() throws Exception {
    mockMvc.perform(get("/api/tracks")).andExpect(status().isUnauthorized());
  }
}
