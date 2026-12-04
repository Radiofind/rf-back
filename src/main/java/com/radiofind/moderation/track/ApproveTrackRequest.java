package com.radiofind.moderation.track;

import jakarta.validation.constraints.Size;

public record ApproveTrackRequest(@Size(max = 500) String comment) {
}
