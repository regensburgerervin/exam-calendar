package hu.regensburger.examcalendar.calendar;

import java.time.LocalDateTime;

public record CalendarEventItem(
        Long assessmentEventId,
        String subjectCode,
        String subjectName,
        String eventType,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String location,
        String sourceUrl
) {
}
