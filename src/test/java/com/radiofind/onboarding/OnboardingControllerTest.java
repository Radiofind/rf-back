package com.radiofind.onboarding;

import com.radiofind.artist.entity.ArtistType;
import com.radiofind.config.SecurityConfig;
import com.radiofind.security.CustomUserDetails;
import com.radiofind.security.CustomUserDetailsService;
import com.radiofind.security.JwtAuthenticationFilter;
import com.radiofind.security.JwtService;
import com.radiofind.user.entity.AccountType;
import com.radiofind.user.entity.Role;
import com.radiofind.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OnboardingController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class OnboardingControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private OnboardingService onboardingService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private CustomUserDetailsService userDetailsService;

  @Test
  void onboardingIsCompletedForTheSignedInUser() throws Exception {
    User ada = User.builder().id(7L).email("ada@example.com").role(Role.USER).build();

    mockMvc.perform(put("/api/users/me/onboarding")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"accountType":"MUSICIAN","mainGenres":["JAZZ"],
                 "artistInformation":{"typeOfArtist":"BAND","artistName":"The Engines","description":null}}
                """)
            .with(user(new CustomUserDetails(ada))))
        .andExpect(status().isNoContent());

    verify(onboardingService).complete(7L, new OnboardingRequest(
        AccountType.MUSICIAN,
        List.of("JAZZ"),
        new ArtistInformation(ArtistType.BAND, "The Engines", null)));
  }

  @Test
  void onboardingRequiresSignIn() throws Exception {
    mockMvc.perform(put("/api/users/me/onboarding")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"accountType\":\"LISTENER\",\"mainGenres\":[\"JAZZ\"]}"))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(onboardingService);
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "{\"mainGenres\":[\"JAZZ\"]}",
      "{\"accountType\":\"LISTENER\",\"mainGenres\":[]}",
      "{\"accountType\":\"LISTENER\",\"mainGenres\":[\" \"]}",
      "{\"accountType\":\"LISTENER\",\"mainGenres\":[\"JAZZ\",\"ROCK\",\"POP\",\"PUNK\"]}"
  })
  void invalidOnboardingIsRejected(String body) throws Exception {
    User ada = User.builder().id(7L).email("ada@example.com").role(Role.USER).build();

    mockMvc.perform(put("/api/users/me/onboarding")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .with(user(new CustomUserDetails(ada))))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(onboardingService);
  }

  @Test
  void artistNameLongerThanTheLimitIsRejected() throws Exception {
    User ada = User.builder().id(7L).email("ada@example.com").role(Role.USER).build();

    mockMvc.perform(put("/api/users/me/onboarding")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"accountType\":\"MUSICIAN\",\"mainGenres\":[\"JAZZ\"],"
                + "\"artistInformation\":{\"artistName\":\"" + "a".repeat(151) + "\"}}")
            .with(user(new CustomUserDetails(ada))))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(onboardingService);
  }
}
