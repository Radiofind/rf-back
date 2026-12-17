package com.radiofind.onboarding;

import com.radiofind.user.entity.AccountType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OnboardingRequest(
    @NotNull AccountType accountType,
    @NotEmpty @Size(max = 3) List<@NotBlank String> mainGenres,
    @Valid ArtistInformation artistInformation) {
}
