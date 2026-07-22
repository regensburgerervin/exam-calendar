package hu.regensburger.examcalendar.assessment.importing.source.csv;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;
import hu.regensburger.examcalendar.assessment.AssessmentEventRepository;
import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportErrorCode;
import hu.regensburger.examcalendar.assessment.importing.source.AssessmentEventImportPipeline;
import hu.regensburger.examcalendar.assessment.importing.source.AssessmentEventImportPipelineResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/test-data/academic-catalog-test-data.sql")
@Transactional
class CsvAssessmentEventImportIntegrationTest {

    @Autowired
    private AssessmentEventImportPipeline importPipeline;

    @Autowired
    private AssessmentEventRepository assessmentEventRepository;

    @Test
    void importsValidCsvAndPersistsAssessmentEvent() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                test101,MIDTERM_SECOND_RETAKE,2027-01-11T10:00,2027-01-11T11:30,Integration Room,https://example.com/imported-event
                """;

        LocalDateTime startsAt =
                LocalDateTime.parse("2027-01-11T10:00");

        AssessmentEventImportPipelineResult result =
                importCsv(csv, "valid-import.csv");

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(1, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        List<AssessmentEvent> persistedEvents = findMatchingEvents(
                "TEST101",
                EventType.MIDTERM_SECOND_RETAKE,
                startsAt,
                LocalDateTime.parse("2027-01-11T11:30")
        );

        assertEquals(1, persistedEvents.size());

        AssessmentEvent persistedEvent =
                persistedEvents.getFirst();

        assertAll(
                () -> assertEquals(
                        -6001L,
                        persistedEvent.getSubject().getId()
                ),
                () -> assertEquals(
                        "TEST101",
                        persistedEvent.getSubject().getCode()
                ),
                () -> assertEquals(
                        EventType.MIDTERM_SECOND_RETAKE,
                        persistedEvent.getEventType()
                ),
                () -> assertEquals(
                        startsAt,
                        persistedEvent.getStartsAt()
                ),
                () -> assertEquals(
                        LocalDateTime.parse("2027-01-11T11:30"),
                        persistedEvent.getEndsAt()
                ),
                () -> assertEquals(
                        "Integration Room",
                        persistedEvent.getLocation()
                ),
                () -> assertEquals(
                        "https://example.com/imported-event",
                        persistedEvent.getSourceUrl()
                ),
                () -> assertTrue(persistedEvent.isOptional()),
                () -> assertFalse(persistedEvent.isDefaultIncluded())
        );
    }

    @Test
    void combinesSourceAndImportErrorsWhilePersistingValidRows() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                TEST102,MIDTERM,2027-02-01T10:00,2027-02-01T11:00,Valid Room,https://example.com/valid
                TEST101,NOT_REAL,2027-02-02T10:00,2027-02-02T11:00,Invalid Room,
                UNKNOWN101,MIDTERM,2027-02-03T10:00,2027-02-03T11:00,Unknown Subject Room,
                """;

        AssessmentEventImportPipelineResult result =
                importCsv(csv, "mixed-import.csv");

        assertAll(
                () -> assertEquals(3, result.receivedCount()),
                () -> assertEquals(1, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(2, result.rejectedCount()),
                () -> assertEquals(2, result.errors().size())
        );

        assertEquals(
                List.of(
                        AssessmentEventImportErrorCode.INVALID_EVENT_TYPE,
                        AssessmentEventImportErrorCode.SUBJECT_NOT_FOUND
                ),
                result.errors().stream()
                        .map(error -> error.code())
                        .toList()
        );

        assertEquals(
                List.of(3, 4),
                result.errors().stream()
                        .map(error -> error.sourceRowNumber())
                        .toList()
        );

        assertEquals(
                List.of("eventType", "subjectCode"),
                result.errors().stream()
                        .map(error -> error.fieldName())
                        .toList()
        );

        assertTrue(
                result.errors().stream().allMatch(
                        error -> "mixed-import.csv".equals(
                                error.sourceName()
                        )
                )
        );

        assertEquals(
                1,
                findEventsStartingAt(
                        LocalDateTime.parse("2027-02-01T10:00")
                ).size()
        );

        assertTrue(
                findEventsStartingAt(
                        LocalDateTime.parse("2027-02-02T10:00")
                ).isEmpty()
        );

        assertTrue(
                findEventsStartingAt(
                        LocalDateTime.parse("2027-02-03T10:00")
                ).isEmpty()
        );
    }

    @Test
    void detectsExistingAssessmentEventAsDuplicate() {
        String csv = """
                subjectCode,eventType,startsAt,endsAt,location,sourceUrl
                TEST101,MIDTERM,2026-10-15T10:00,2026-10-15T12:00,Replacement Room,https://example.com/replacement
                """;

        long eventCountBeforeImport =
                assessmentEventRepository.count();

        AssessmentEventImportPipelineResult result =
                importCsv(csv, "duplicate-import.csv");

        assessmentEventRepository.flush();

        long eventCountAfterImport =
                assessmentEventRepository.count();

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(1, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty()),
                () -> assertEquals(
                        eventCountBeforeImport,
                        eventCountAfterImport
                )
        );

        List<AssessmentEvent> matchingEvents =
                findMatchingEvents(
                        "TEST101",
                        EventType.MIDTERM,
                        LocalDateTime.parse("2026-10-15T10:00"),
                        LocalDateTime.parse("2026-10-15T12:00")
                );

        assertEquals(1, matchingEvents.size());

        AssessmentEvent existingEvent =
                matchingEvents.getFirst();

        assertAll(
                () -> assertEquals(
                        "Test Building A, Room 101",
                        existingEvent.getLocation()
                ),
                () -> assertEquals(
                        "https://example.com/test-assessments/test101-midterm",
                        existingEvent.getSourceUrl()
                )
        );
    }

    private AssessmentEventImportPipelineResult importCsv(
            String csv,
            String sourceName
    ) {
        CsvAssessmentEventSourceAdapter adapter =
                new CsvAssessmentEventSourceAdapter(
                        new StringReader(csv),
                        sourceName
                );

        return importPipeline.importFrom(adapter);
    }

    private List<AssessmentEvent> findEventsStartingAt(
            LocalDateTime startsAt
    ) {
        assessmentEventRepository.flush();

        return assessmentEventRepository.findAll()
                .stream()
                .filter(event -> startsAt.equals(event.getStartsAt()))
                .toList();
    }

    private List<AssessmentEvent> findMatchingEvents(
            String subjectCode,
            EventType eventType,
            LocalDateTime startsAt,
            LocalDateTime endsAt
    ) {
        assessmentEventRepository.flush();

        return assessmentEventRepository.findAll()
                .stream()
                .filter(event -> subjectCode.equals(
                        event.getSubject().getCode()
                ))
                .filter(event -> eventType == event.getEventType())
                .filter(event -> startsAt.equals(event.getStartsAt()))
                .filter(event -> Objects.equals(
                        endsAt,
                        event.getEndsAt()
                ))
                .toList();
    }
}