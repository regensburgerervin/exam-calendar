package hu.regensburger.examcalendar.assessment.importing;

import java.util.List;

public record AssessmentEventImportResult(
        int receivedCount,
        int importedCount,
        int duplicateCount,
        int rejectedCount,
        List<AssessmentEventImportError> errors
) {
}
