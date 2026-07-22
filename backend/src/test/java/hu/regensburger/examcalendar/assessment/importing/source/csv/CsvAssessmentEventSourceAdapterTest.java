package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportErrorCode;
import hu.regensburger.examcalendar.assessment.importing.source.AssessmentEventSourceReadResult;
import hu.regensburger.examcalendar.assessment.importing.source.SourceReadException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvAssessmentEventSourceAdapterTest {

    @Test
    void readsValidMultiRowCsv() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl,notes
                BMEVISZAA00,MIDTERM,2026-10-12T10:00,2026-10-12T11:30,IB028,https://example.com/1,ignored
                BMEVIAUAC03,FINAL_EXAM,2026-12-18T08:00,,QBF08,,also ignored
                """;

        AssessmentEventSourceReadResult result =
                read(csv, "test.csv");

        List<AssessmentEventImportCandidate> candidates =
                result.candidates();

        assertAll(
                () -> assertEquals(2, result.receivedCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertEquals(2, candidates.size()),
                () -> assertTrue(result.errors().isEmpty())
        );

        assertAll(
                () -> assertEquals(
                        List.of(2, 3),
                        candidates.stream()
                                .map(AssessmentEventImportCandidate::sourceRowNumber)
                                .toList()
                ),
                () -> assertTrue(candidates.stream().allMatch(
                        candidate -> "test.csv".equals(
                                candidate.sourceName()
                        )
                )),
                () -> assertEquals(
                        List.of("BMEVISZAA00", "BMEVIAUAC03"),
                        candidates.stream()
                                .map(AssessmentEventImportCandidate::subjectCode)
                                .toList()
                )
        );
    }

    @Test
    void continuesAfterRejectedRowAndAggregatesResults() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,2026-10-12T10:00,,IB028,
                BMEVIAUAC03,NOT_REAL,Tuesday,,QBF08,
                BMEVIMIAA01,MIDTERM,2026-10-15T12:00,,,
                """;

        AssessmentEventSourceReadResult result =
                read(csv, "test.csv");

        assertAll(
                () -> assertEquals(3, result.receivedCount()),
                () -> assertEquals(1, result.rejectedCount()),
                () -> assertEquals(2, result.candidates().size()),
                () -> assertEquals(2, result.errors().size())
        );

        assertEquals(
                List.of(2, 4),
                result.candidates().stream()
                        .map(AssessmentEventImportCandidate::sourceRowNumber)
                        .toList()
        );

        assertEquals(
                List.of(
                        AssessmentEventImportErrorCode.INVALID_EVENT_TYPE,
                        AssessmentEventImportErrorCode.INVALID_DATE_TIME
                ),
                result.errors().stream()
                        .map(error -> error.code())
                        .toList()
        );

        assertAll(
                () -> assertTrue(result.errors().stream().allMatch(
                        error -> Integer.valueOf(3).equals(
                                error.sourceRowNumber()
                        )
                )),
                () -> assertTrue(result.errors().stream().allMatch(
                        error -> "test.csv".equals(error.sourceName())
                )),
                () -> assertTrue(result.errors().stream().allMatch(
                        error -> "BMEVIAUAC03".equals(
                                error.subjectCode()
                        )
                ))
        );
    }

    @Test
    void countsRejectedRowsSeparatelyFromErrors() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                ,NOT_REAL,Tuesday,also-wrong,IB028,
                """;

        AssessmentEventSourceReadResult result =
                read(csv, "test.csv");

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(1, result.rejectedCount()),
                () -> assertTrue(result.candidates().isEmpty()),
                () -> assertEquals(4, result.errors().size())
        );

        assertTrue(result.errors().stream().allMatch(
                error -> Integer.valueOf(2).equals(
                        error.sourceRowNumber()
                )
        ));
    }

    @Test
    void rejectsCsvWithMissingRequiredHeader() {
        String csv = """
                subjectCode,eventType,location
                BMEVISZAA00,MIDTERM,IB028
                """;

        SourceReadException exception = assertThrows(
                SourceReadException.class,
                () -> read(csv, "test.csv")
        );

        assertEquals(
                "CSV source 'test.csv' is missing required headers: startsAt",
                exception.getMessage()
        );
    }

    @Test
    void reportsMultipleMissingHeadersInSortedOrder() {
        String csv = """
                startsAt,location
                2026-10-12T10:00,IB028
                """;

        SourceReadException exception = assertThrows(
                SourceReadException.class,
                () -> read(csv, "test.csv")
        );

        assertEquals(
                "CSV source 'test.csv' is missing required headers: "
                        + "eventType, subjectCode",
                exception.getMessage()
        );
    }

    @Test
    void allowsOptionalHeadersToBeAbsent() {
        String csv = """
                subjectCode,eventType,startsAt
                BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """;

        AssessmentEventSourceReadResult result =
                read(csv, "test.csv");

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertEquals(1, result.candidates().size()),
                () -> assertTrue(result.errors().isEmpty())
        );

        AssessmentEventImportCandidate candidate =
                result.candidates().getFirst();

        assertAll(
                () -> assertEquals(2, candidate.sourceRowNumber()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        candidate.subjectCode()
                ),
                () -> assertNull(candidate.endsAt()),
                () -> assertNull(candidate.location()),
                () -> assertNull(candidate.sourceUrl())
        );
    }

    @Test
    void returnsEmptyResultForHeaderOnlyCsv() {
        String csv = """
                subjectCode,eventType,startsAt
                """;

        AssessmentEventSourceReadResult result =
                read(csv, "test.csv");

        assertAll(
                () -> assertEquals(0, result.receivedCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.candidates().isEmpty()),
                () -> assertTrue(result.errors().isEmpty())
        );
    }

    @Test
    void rejectsCompletelyEmptyInput() {
        SourceReadException exception = assertThrows(
                SourceReadException.class,
                () -> read("", "empty.csv")
        );

        assertEquals(
                "CSV source 'empty.csv' is missing required headers: "
                        + "eventType, startsAt, subjectCode",
                exception.getMessage()
        );
    }

    @Test
    void wrapsMalformedCsvFailure() {
        String csv = """
                subjectCode,eventType,startsAt
                "BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """;

        SourceReadException exception = assertThrows(
                SourceReadException.class,
                () -> read(csv, "broken.csv")
        );

        assertAll(
                () -> assertEquals(
                        "Could not read assessment-event CSV source "
                                + "'broken.csv'",
                        exception.getMessage()
                ),
                () -> assertInstanceOf(
                        IOException.class,
                        exception.getCause()
                )
        );
    }

    @Test
    void wrapsReaderFailureAndPreservesOriginalCause() {
        IOException failure =
                new IOException("Simulated reader failure");

        Reader failingReader = new FailingReader(failure);

        CsvAssessmentEventSourceAdapter adapter =
                new CsvAssessmentEventSourceAdapter(
                        failingReader,
                        "unreadable.csv"
                );

        SourceReadException exception = assertThrows(
                SourceReadException.class,
                adapter::read
        );

        assertAll(
                () -> assertEquals(
                        "Could not read assessment-event CSV source "
                                + "'unreadable.csv'",
                        exception.getMessage()
                ),
                () -> assertSame(failure, exception.getCause())
        );
    }

    @Test
    void rejectsNullSource() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CsvAssessmentEventSourceAdapter(
                        null,
                        "test.csv"
                )
        );
    }

    @Test
    void rejectsNullSourceName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CsvAssessmentEventSourceAdapter(
                        new StringReader(""),
                        null
                )
        );
    }

    @Test
    void rejectsBlankSourceName() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new CsvAssessmentEventSourceAdapter(
                                new StringReader(""),
                                ""
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new CsvAssessmentEventSourceAdapter(
                                new StringReader(""),
                                "   "
                        )
                )
        );
    }

    private AssessmentEventSourceReadResult read(
            String csv,
            String sourceName
    ) {
        CsvAssessmentEventSourceAdapter adapter =
                new CsvAssessmentEventSourceAdapter(
                        new StringReader(csv),
                        sourceName
                );

        return adapter.read();
    }

    private static final class FailingReader extends Reader {

        private final IOException failure;

        private FailingReader(IOException failure) {
            this.failure = failure;
        }

        @Override
        public int read(
                char[] buffer,
                int offset,
                int length
        ) throws IOException {
            if (length == 0) {
                return 0;
            }

            throw failure;
        }

        @Override
        public void close() {
            // Nothing to close in this test reader.
        }
    }
}