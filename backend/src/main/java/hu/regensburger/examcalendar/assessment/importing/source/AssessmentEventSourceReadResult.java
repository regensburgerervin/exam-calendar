package hu.regensburger.examcalendar.assessment.importing.source;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;

import java.util.List;

public record AssessmentEventSourceReadResult(
        List<AssessmentEventImportCandidate> candidates,
        List<AssessmentEventImportError> errors
) {
}
