package hu.regensburger.examcalendar.assessment.importing;

public record AssessmentEventImportError(
        Integer sourceRowNumber,
        String sourceName,
        String subjectCode,
        AssessmentEventImportErrorCode code,
        String fieldName,
        String message
) {
}
