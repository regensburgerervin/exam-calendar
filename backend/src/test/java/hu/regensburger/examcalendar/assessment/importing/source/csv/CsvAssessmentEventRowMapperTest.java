package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportErrorCode;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvAssessmentEventRowMapperTest {

    private final CsvAssessmentEventRowMapper rowMapper =
            new CsvAssessmentEventRowMapper();

    @Test
    void mapsValidRecordToCandidate() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,2026-10-12T10:00,2026-10-12T12:00,IB028,https://example.com/events
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        assertTrue(result.isSuccessful());
        assertTrue(result.errors().isEmpty());

        AssessmentEventImportCandidate candidate = result.candidate();

        assertNotNull(candidate);

        assertAll(
                () -> assertEquals(2, candidate.sourceRowNumber()),
                () -> assertEquals("test.csv", candidate.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        candidate.subjectCode()
                ),
                () -> assertEquals(
                        EventType.MIDTERM,
                        candidate.eventType()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 10, 12, 10, 0),
                        candidate.startsAt()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 10, 12, 12, 0),
                        candidate.endsAt()
                ),
                () -> assertEquals("IB028", candidate.location()),
                () -> assertEquals(
                        "https://example.com/events",
                        candidate.sourceUrl()
                )
        );
    }

    @Test
    void normalizesValuesAndConvertsBlankOptionalFieldsToNull()
            throws IOException {

        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                  bmeviszaa00  ,  midterm_retake  ,2026-10-12T10:00,,,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        assertTrue(result.isSuccessful());
        assertTrue(result.errors().isEmpty());

        AssessmentEventImportCandidate candidate = result.candidate();

        assertNotNull(candidate);

        assertAll(
                () -> assertEquals(
                        "BMEVISZAA00",
                        candidate.subjectCode()
                ),
                () -> assertEquals(
                        EventType.MIDTERM_RETAKE,
                        candidate.eventType()
                ),
                () -> assertEquals(
                        LocalDateTime.of(2026, 10, 12, 10, 0),
                        candidate.startsAt()
                ),
                () -> assertNull(candidate.endsAt()),
                () -> assertNull(candidate.location()),
                () -> assertNull(candidate.sourceUrl())
        );
    }

    @Test
    void allowsOptionalColumnsToBeAbsent() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt
                BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        assertTrue(result.isSuccessful());

        AssessmentEventImportCandidate candidate = result.candidate();

        assertNotNull(candidate);

        assertAll(
                () -> assertNull(candidate.endsAt()),
                () -> assertNull(candidate.location()),
                () -> assertNull(candidate.sourceUrl())
        );
    }

    @Test
    void allowsOptionalCellsToBeMissingFromRecord() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        assertTrue(result.isSuccessful());

        AssessmentEventImportCandidate candidate = result.candidate();

        assertNotNull(candidate);

        assertAll(
                () -> assertNull(candidate.endsAt()),
                () -> assertNull(candidate.location()),
                () -> assertNull(candidate.sourceUrl())
        );
    }

    @Test
    void rejectsMissingRequiredSubjectCode() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                ,MIDTERM,2026-10-12T10:00,,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertNull(error.subjectCode()),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                        error.code()
                ),
                () -> assertEquals(
                        "subjectCode",
                        error.fieldName()
                )
        );
    }

    @Test
    void rejectsMissingRequiredEventType() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                bmeviszaa00,,2026-10-12T10:00,,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        error.subjectCode()
                ),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                        error.code()
                ),
                () -> assertEquals(
                        "eventType",
                        error.fieldName()
                )
        );
    }

    @Test
    void rejectsMissingRequiredStartsAt() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,,2026-10-12T12:00,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        error.subjectCode()
                ),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                        error.code()
                ),
                () -> assertEquals(
                        "startsAt",
                        error.fieldName()
                )
        );
    }

    @Test
    void rejectsInvalidEventType() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                bmeviszaa00,NOT_REAL,2026-10-12T10:00,,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        error.subjectCode()
                ),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.INVALID_EVENT_TYPE,
                        error.code()
                ),
                () -> assertEquals(
                        "eventType",
                        error.fieldName()
                )
        );
    }

    @Test
    void rejectsInvalidStartDateTime() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,Tuesday,,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        error.subjectCode()
                ),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.INVALID_DATE_TIME,
                        error.code()
                ),
                () -> assertEquals(
                        "startsAt",
                        error.fieldName()
                )
        );
    }

    @Test
    void rejectsInvalidOptionalEndDateTime() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                BMEVISZAA00,MIDTERM,2026-10-12T10:00,not-a-date,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        AssessmentEventImportError error =
                assertSingleError(result);

        assertAll(
                () -> assertEquals(2, error.sourceRowNumber()),
                () -> assertEquals("test.csv", error.sourceName()),
                () -> assertEquals(
                        "BMEVISZAA00",
                        error.subjectCode()
                ),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.INVALID_DATE_TIME,
                        error.code()
                ),
                () -> assertEquals(
                        "endsAt",
                        error.fieldName()
                )
        );
    }

    @Test
    void collectsMultipleErrorsFromOneRecord() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                ,NOT_REAL,Tuesday,also-wrong,IB028,
                """);

        CsvRowMappingResult result =
                rowMapper.map(record, 2, "test.csv");

        assertAll(
                () -> assertFalse(result.isSuccessful()),
                () -> assertNull(result.candidate()),
                () -> assertEquals(4, result.errors().size())
        );

        List<AssessmentEventImportError> errors =
                result.errors();

        assertEquals(
                List.of(
                        AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                        AssessmentEventImportErrorCode.INVALID_EVENT_TYPE,
                        AssessmentEventImportErrorCode.INVALID_DATE_TIME,
                        AssessmentEventImportErrorCode.INVALID_DATE_TIME
                ),
                errors.stream()
                        .map(AssessmentEventImportError::code)
                        .toList()
        );

        assertEquals(
                List.of(
                        "subjectCode",
                        "eventType",
                        "startsAt",
                        "endsAt"
                ),
                errors.stream()
                        .map(AssessmentEventImportError::fieldName)
                        .toList()
        );

        assertAll(
                () -> assertTrue(errors.stream().allMatch(
                        error -> Integer.valueOf(2)
                                .equals(error.sourceRowNumber())
                )),
                () -> assertTrue(errors.stream().allMatch(
                        error -> "test.csv".equals(error.sourceName())
                )),
                () -> assertTrue(errors.stream().allMatch(
                        error -> error.subjectCode() == null
                ))
        );
    }

    @Test
    void rejectsNullRecord() {
        assertThrows(
                NullPointerException.class,
                () -> rowMapper.map(
                        null,
                        2,
                        "test.csv"
                )
        );
    }

    @Test
    void rejectsNullSourceName() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt
                BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """);

        assertThrows(
                NullPointerException.class,
                () -> rowMapper.map(
                        record,
                        2,
                        null
                )
        );
    }

    @Test
    void rejectsNonPositiveSourceRowNumber() throws IOException {
        CSVRecord record = parseSingleRecord("""
                subjectCode,eventType,startsAt
                BMEVISZAA00,MIDTERM,2026-10-12T10:00
                """);

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> rowMapper.map(
                                record,
                                0,
                                "test.csv"
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> rowMapper.map(
                                record,
                                -1,
                                "test.csv"
                        )
                )
        );
    }

    private AssessmentEventImportError assertSingleError(
            CsvRowMappingResult result
    ) {
        assertFalse(result.isSuccessful());
        assertNull(result.candidate());
        assertEquals(1, result.errors().size());

        return result.errors().getFirst();
    }

    private CSVRecord parseSingleRecord(String csv)
            throws IOException {

        try (CSVParser parser = CSVFormat.RFC4180.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get()
                .parse(new StringReader(csv))) {

            List<CSVRecord> records = parser.getRecords();

            assertEquals(
                    1,
                    records.size(),
                    "Test CSV must contain exactly one data row"
            );

            return records.getFirst();
        }
    }
}