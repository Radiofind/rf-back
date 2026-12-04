package com.radiofind.moderation.track;

import com.radiofind.track.review.RejectionReason;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RejectTrackRequest(
    @NotNull RejectionReason reason,
    @NotBlank @Size(max = 500) String comment) {
}
