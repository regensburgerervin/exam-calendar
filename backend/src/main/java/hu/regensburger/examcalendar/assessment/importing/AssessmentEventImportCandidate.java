package hu.regensburger.examcalendar.assessment.importing;

import hu.regensburger.examcalendar.assessment.EventType;

import java.time.LocalDateTime;

public record AssessmentEventImportCandidate(
        Integer sourceRowNumber,
        String sourceName,
        String subjectCode,
        EventType eventType,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String location,
        String sourceUrl
) {
}
