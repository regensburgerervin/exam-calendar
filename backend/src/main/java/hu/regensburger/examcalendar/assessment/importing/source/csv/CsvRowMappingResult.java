package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;

import java.util.List;
import java.util.Objects;

public record CsvRowMappingResult(
        AssessmentEventImportCandidate candidate,
        List<AssessmentEventImportError> errors
) {
    public CsvRowMappingResult {
        Objects.requireNonNull(errors, "errors must not be null");
        errors = List.copyOf(errors);

        if (candidate != null && !errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "successful mapping must not contain errors"
            );
        }

        if (candidate == null && errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "rejected mapping must contain at least one error"
            );
        }
    }

    static CsvRowMappingResult success(
            AssessmentEventImportCandidate candidate
    ) {
        Objects.requireNonNull(candidate, "candidate must not be null");

        return new CsvRowMappingResult(
                candidate,
                List.of()
        );
    }

    static CsvRowMappingResult rejected(
            List<AssessmentEventImportError> errors
    ) {
        return new CsvRowMappingResult(
                null,
                errors
        );
    }

    boolean isSuccessful() {
        return candidate != null;
    }


}
