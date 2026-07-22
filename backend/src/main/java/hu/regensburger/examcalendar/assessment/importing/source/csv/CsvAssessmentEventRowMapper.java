package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportErrorCode;
import org.apache.commons.csv.CSVRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

final class CsvAssessmentEventRowMapper {

    CsvRowMappingResult map(
            CSVRecord record,
            int sourceRowNumber,
            String sourceName
    ) {
        Objects.requireNonNull(record, "record must not be null");
        Objects.requireNonNull(sourceName, "sourceName must not be null");

        if (sourceRowNumber < 1) {
            throw new IllegalArgumentException(
                    "sourceRowNumber must be positive"
            );
        }

        List<AssessmentEventImportError> errors = new ArrayList<>();

        String subjectCode = readRequiredValue(
                record,
                CsvAssessmentEventColumn.SUBJECT_CODE,
                sourceRowNumber,
                sourceName,
                null,
                errors
        );

        if (subjectCode != null) {
            subjectCode = subjectCode.toUpperCase(Locale.ROOT);
        }

        String rawEventType = readRequiredValue(
                record,
                CsvAssessmentEventColumn.EVENT_TYPE,
                sourceRowNumber,
                sourceName,
                subjectCode,
                errors
        );

        String rawStartsAt = readRequiredValue(
                record,
                CsvAssessmentEventColumn.STARTS_AT,
                sourceRowNumber,
                sourceName,
                subjectCode,
                errors
        );

        String rawEndsAt = readOptionalValue(
                record,
                CsvAssessmentEventColumn.ENDS_AT
        );

        String location = readOptionalValue(
                record,
                CsvAssessmentEventColumn.LOCATION
        );

        String sourceUrl = readOptionalValue(
                record,
                CsvAssessmentEventColumn.SOURCE_URL
        );

        EventType eventType = parseEventType(
                rawEventType,
                sourceRowNumber,
                sourceName,
                subjectCode,
                errors
        );

        LocalDateTime startsAt = parseDateTime(
                rawStartsAt,
                CsvAssessmentEventColumn.STARTS_AT,
                sourceRowNumber,
                sourceName,
                subjectCode,
                errors
        );

        LocalDateTime endsAt = parseDateTime(
                rawEndsAt,
                CsvAssessmentEventColumn.ENDS_AT,
                sourceRowNumber,
                sourceName,
                subjectCode,
                errors
        );

        if (!errors.isEmpty()) {
            return CsvRowMappingResult.rejected(errors);
        }

        AssessmentEventImportCandidate candidate =
                new AssessmentEventImportCandidate(
                        sourceRowNumber,
                        sourceName,
                        subjectCode,
                        eventType,
                        startsAt,
                        endsAt,
                        location,
                        sourceUrl
                );

        return CsvRowMappingResult.success(candidate);
    }

    private String readRequiredValue(
            CSVRecord record,
            CsvAssessmentEventColumn column,
            int sourceRowNumber,
            String sourceName,
            String subjectCode,
            List<AssessmentEventImportError> errors
    ) {
        String value = record.get(column.header()).trim();

        if (value.isBlank()) {
            errors.add(createError(
                    sourceRowNumber,
                    sourceName,
                    subjectCode,
                    column,
                    AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                    "Required value is missing"
            ));

            return null;
        }

        return value;
    }

    private String readOptionalValue(
            CSVRecord record,
            CsvAssessmentEventColumn column
    ) {
        if (!record.isMapped(column.header())
                || !record.isSet(column.header())) {
            return null;
        }

        String value = record.get(column.header()).trim();

        return value.isBlank() ? null : value;
    }

    private EventType parseEventType(
            String rawValue,
            int sourceRowNumber,
            String sourceName,
            String subjectCode,
            List<AssessmentEventImportError> errors
    ) {
        if (rawValue == null) {
            return null;
        }

        String normalizedValue =
                rawValue.toUpperCase(Locale.ROOT);

        try {
            return EventType.valueOf(normalizedValue);
        } catch (IllegalArgumentException exception) {
            errors.add(createError(
                    sourceRowNumber,
                    sourceName,
                    subjectCode,
                    CsvAssessmentEventColumn.EVENT_TYPE,
                    AssessmentEventImportErrorCode.INVALID_EVENT_TYPE,
                    "Unsupported event type: " + rawValue
            ));

            return null;
        }
    }

    private LocalDateTime parseDateTime(
            String rawValue,
            CsvAssessmentEventColumn column,
            int sourceRowNumber,
            String sourceName,
            String subjectCode,
            List<AssessmentEventImportError> errors
    ) {
        if (rawValue == null) {
            return null;
        }

        try {
            return LocalDateTime.parse(
                    rawValue,
                    DateTimeFormatter.ISO_LOCAL_DATE_TIME
            );
        } catch (DateTimeParseException exception) {
            errors.add(createError(
                    sourceRowNumber,
                    sourceName,
                    subjectCode,
                    column,
                    AssessmentEventImportErrorCode.INVALID_DATE_TIME,
                    "Expected ISO local date-time format, for example "
                            + "2026-10-12T10:00"
            ));

            return null;
        }
    }

    private AssessmentEventImportError createError(
            int sourceRowNumber,
            String sourceName,
            String subjectCode,
            CsvAssessmentEventColumn column,
            AssessmentEventImportErrorCode code,
            String message
    ) {
        return new AssessmentEventImportError(
                sourceRowNumber,
                sourceName,
                subjectCode,
                code,
                column.header(),
                message
        );
    }
}