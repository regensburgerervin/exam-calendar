package hu.regensburger.examcalendar.assessment.importing.source;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;

import java.util.List;
import java.util.Objects;

public record AssessmentEventSourceReadResult(
        int receivedCount,
        int rejectedCount,
        List<AssessmentEventImportCandidate> candidates,
        List<AssessmentEventImportError> errors
) {
    public AssessmentEventSourceReadResult {
        candidates = List.copyOf(
                Objects.requireNonNull(candidates)
        );

        errors = List.copyOf(
                Objects.requireNonNull(errors)
        );

        if (receivedCount != candidates.size() + rejectedCount) {
            throw new IllegalArgumentException(
                    "receivedCount must equal candidate count plus rejectedCount"
            );
        }
    }
}
