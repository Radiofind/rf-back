package com.radiofind.onboarding;

import com.radiofind.artist.entity.ArtistType;
import jakarta.validation.constraints.Size;

public record ArtistInformation(
    ArtistType typeOfArtist,
    @Size(max = 150) String artistName,
    @Size(max = 3000) String description) {
}
