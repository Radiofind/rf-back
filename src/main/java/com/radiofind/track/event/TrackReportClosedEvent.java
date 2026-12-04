package com.radiofind.track.event;

import com.radiofind.track.entity.Track;
import com.radiofind.track.report.TrackReportStatus;
import com.radiofind.user.entity.User;

public record TrackReportClosedEvent(User reporter, Track track, TrackReportStatus outcome) {
}
