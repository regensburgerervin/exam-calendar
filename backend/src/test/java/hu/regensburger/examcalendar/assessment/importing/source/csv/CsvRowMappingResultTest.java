package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class CsvRowMappingResultTest {

    @Test
    void createsSuccessfulResult() {
        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 12, 10, 0),
                LocalDateTime.of(2026, 10, 12, 12, 0),
                "IB028",
                "https://example.com/assessment-events"
        );

        CsvRowMappingResult result =
                CsvRowMappingResult.success(candidate);

        assertAll(
                () -> assertSame(candidate, result.candidate()),
                () -> assertTrue(result.errors().isEmpty()),
                () -> assertTrue(result.isSuccessful())
        );
    }

    @Test
    void createsRejectedResult() {
        AssessmentEventImportError firstError =
                mock(AssessmentEventImportError.class);

        AssessmentEventImportError secondError =
                mock(AssessmentEventImportError.class);

        CsvRowMappingResult result =
                CsvRowMappingResult.rejected(
                        List.of(firstError, secondError)
                );

        assertAll(
                () -> assertNull(result.candidate()),
                () -> assertEquals(
                        List.of(firstError, secondError),
                        result.errors()
                ),
                () -> assertFalse(result.isSuccessful())
        );
    }

    @Test
    void rejectsCandidateCombinedWithErrors() {
        AssessmentEventImportCandidate candidate = candidate(
                3,
                "test.csv",
                "BMEVIAUAC03",
                EventType.MIDTERM_RETAKE,
                LocalDateTime.of(2026, 10, 19, 10, 0),
                LocalDateTime.of(2026, 10, 19, 12, 0),
                "Q-I",
                null
        );

        AssessmentEventImportError error =
                mock(AssessmentEventImportError.class);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CsvRowMappingResult(
                        candidate,
                        List.of(error)
                )
        );

        assertEquals(
                "successful mapping must not contain errors",
                exception.getMessage()
        );
    }

    @Test
    void rejectsMissingCandidateAndErrors() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CsvRowMappingResult(
                        null,
                        List.of()
                )
        );

        assertEquals(
                "rejected mapping must contain at least one error",
                exception.getMessage()
        );
    }

    @Test
    void rejectsNullErrorsList() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new CsvRowMappingResult(
                        null,
                        null
                )
        );

        assertEquals(
                "errors must not be null",
                exception.getMessage()
        );
    }

    @Test
    void successFactoryRejectsNullCandidate() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> CsvRowMappingResult.success(null)
        );

        assertEquals(
                "candidate must not be null",
                exception.getMessage()
        );
    }

    @Test
    void rejectedFactoryRejectsEmptyErrors() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> CsvRowMappingResult.rejected(List.of())
        );

        assertEquals(
                "rejected mapping must contain at least one error",
                exception.getMessage()
        );
    }

    @Test
    void defensivelyCopiesErrors() {
        AssessmentEventImportError error =
                mock(AssessmentEventImportError.class);

        List<AssessmentEventImportError> mutableErrors =
                new ArrayList<>();

        mutableErrors.add(error);

        CsvRowMappingResult result =
                CsvRowMappingResult.rejected(mutableErrors);

        mutableErrors.clear();

        assertAll(
                () -> assertEquals(1, result.errors().size()),
                () -> assertSame(error, result.errors().getFirst())
        );
    }

    @Test
    void exposesUnmodifiableErrorList() {
        AssessmentEventImportError error =
                mock(AssessmentEventImportError.class);

        AssessmentEventImportError anotherError =
                mock(AssessmentEventImportError.class);

        CsvRowMappingResult result =
                CsvRowMappingResult.rejected(List.of(error));

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.errors().add(anotherError)
        );
    }

    @Test
    void rejectsErrorListContainingNull() {
        List<AssessmentEventImportError> errors =
                new ArrayList<>();

        errors.add(null);

        assertThrows(
                NullPointerException.class,
                () -> CsvRowMappingResult.rejected(errors)
        );
    }

    private AssessmentEventImportCandidate candidate(
            int rowNumber,
            String sourceName,
            String subjectCode,
            EventType eventType,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            String location,
            String sourceUrl
    ) {
        return new AssessmentEventImportCandidate(
                rowNumber,
                sourceName,
                subjectCode,
                eventType,
                startsAt,
                endsAt,
                location,
                sourceUrl
        );
    }
}
