package hu.regensburger.examcalendar.assessment;

import java.time.LocalDateTime;

public record AssessmentEventResponse(
        Long id,
        Long subjectId,
        String subjectCode,
        String subjectName,
        String eventType,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String location,
        String sourceUrl,
        boolean optional,
        boolean defaultIncluded
) {
}
