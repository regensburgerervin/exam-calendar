package hu.regensburger.examcalendar.assessment.importing.source;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;

import java.util.List;
import java.util.Objects;

public record AssessmentEventImportPipelineResult(
        int receivedCount,
        int importedCount,
        int duplicateCount,
        int rejectedCount,
        List<AssessmentEventImportError> errors
) {
    public AssessmentEventImportPipelineResult {
        errors = List.copyOf(
                Objects.requireNonNull(errors)
        );

        if (receivedCount != importedCount + duplicateCount + rejectedCount) {
            throw new IllegalArgumentException(
                    "Pipeline result counts are inconsistent"
            );
        }
    }
}
