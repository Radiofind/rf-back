package com.radiofind.track.review;

import java.time.Instant;

public record RejectionReasonResponse(RejectionReason reason, String details, Instant reviewedAt) {
}
