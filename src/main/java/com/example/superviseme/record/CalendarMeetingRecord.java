package com.example.superviseme.record;

import java.time.LocalDateTime;

public record CalendarMeetingRecord(
        String id,
        String title,
        LocalDateTime start,
        LocalDateTime end
) {
}
