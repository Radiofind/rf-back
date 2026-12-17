package com.radiofind.onboarding;

import com.radiofind.artist.entity.ArtistProfile;
import com.radiofind.artist.entity.ArtistType;
import com.radiofind.genre.service.GenreCatalog;
import com.radiofind.user.entity.AccountType;
import com.radiofind.user.entity.User;
import com.radiofind.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OnboardingService {

  private final UserRepository userRepository;
  private final GenreCatalog genreCatalog;

  @Transactional
  public void complete(Long userId, OnboardingRequest request) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    if (user.isOnboardingCompleted()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Onboarding is already completed");
    }

    List<String> mainGenres = request.mainGenres().stream().distinct().toList();

    if (!mainGenres.stream().allMatch(genreCatalog::isTopLevelGroup)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown genre");
    }

    if (request.accountType() == AccountType.LISTENER && request.artistInformation() != null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Listeners have no artist information");
    }

    ArtistProfile artistProfile = user.getArtistProfile();

    if (request.artistInformation() != null) {
      applyArtistInformation(artistProfile, request.artistInformation());
    }

    artistProfile.getMainGenres().clear();
    artistProfile.getMainGenres().addAll(mainGenres);
    user.setAccountType(request.accountType());
    user.setOnboardingCompleted(true);
  }

  private void applyArtistInformation(ArtistProfile artistProfile, ArtistInformation artistInformation) {
    artistProfile.setType(Objects.requireNonNullElse(artistInformation.typeOfArtist(), ArtistType.DEFAULT));
    artistProfile.setArtistName(blankToNull(artistInformation.artistName()));
    artistProfile.setDescription(blankToNull(artistInformation.description()));
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
