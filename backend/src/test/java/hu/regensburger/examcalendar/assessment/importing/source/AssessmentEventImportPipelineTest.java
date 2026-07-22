package hu.regensburger.examcalendar.assessment.importing.source;

import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportCandidate;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportError;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportResult;
import hu.regensburger.examcalendar.assessment.importing.AssessmentEventImportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssessmentEventImportPipelineTest {

    @Mock
    private AssessmentEventSourceAdapter sourceAdapter;

    @Mock
    private AssessmentEventImportService importService;

    private AssessmentEventImportPipeline pipeline;

    @BeforeEach
    void setUp() {
        pipeline = new AssessmentEventImportPipeline(importService);
    }

    @Test
    void importsAllValidCandidates() {
        AssessmentEventImportCandidate firstCandidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 12, 10, 0),
                LocalDateTime.of(2026, 10, 12, 12, 0),
                "IB028",
                null
        );

        AssessmentEventImportCandidate secondCandidate = candidate(
                3,
                "test.csv",
                "BMEVIAUAC03",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 19, 10, 0),
                LocalDateTime.of(2026, 10, 19, 12, 0),
                "Q-I",
                null
        );

        List<AssessmentEventImportCandidate> candidates =
                List.of(firstCandidate, secondCandidate);

        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                2,
                0,
                candidates,
                List.of()
        );

        AssessmentEventImportResult importResult =
                new AssessmentEventImportResult(
                        2,
                        2,
                        0,
                        0,
                        List.of()
                );

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        when(importService.importCandidates(candidates))
                .thenReturn(importResult);

        AssessmentEventImportPipelineResult result =
                pipeline.importFrom(sourceAdapter);

        assertAll(
                () -> assertEquals(2, result.receivedCount()),
                () -> assertEquals(2, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        verify(sourceAdapter).read();
        verify(importService).importCandidates(candidates);
    }

    @Test
    void combinesSourceAndImportResults() {
        AssessmentEventImportCandidate firstCandidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 12, 10, 0),
                LocalDateTime.of(2026, 10, 12, 12, 0),
                "IB028",
                null
        );

        AssessmentEventImportCandidate secondCandidate = candidate(
                3,
                "test.csv",
                "BMEVIAUAC03",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 19, 10, 0),
                LocalDateTime.of(2026, 10, 19, 12, 0),
                "Q-I",
                null
        );

        AssessmentEventImportCandidate thirdCandidate = candidate(
                4,
                "test.csv",
                "BMEVIMIAA02",
                EventType.MIDTERM_RETAKE,
                LocalDateTime.of(2026, 10, 26, 10, 0),
                LocalDateTime.of(2026, 10, 26, 12, 0),
                null,
                "https://example.com/assessment-events"
        );

        List<AssessmentEventImportCandidate> candidates =
                List.of(
                        firstCandidate,
                        secondCandidate,
                        thirdCandidate
                );

        AssessmentEventImportError sourceError =
                mock(AssessmentEventImportError.class);

        AssessmentEventImportError importError =
                mock(AssessmentEventImportError.class);

        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                4,
                1,
                candidates,
                List.of(sourceError)
        );

        AssessmentEventImportResult importResult =
                new AssessmentEventImportResult(
                        3,
                        2,
                        0,
                        1,
                        List.of(importError)
                );

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        when(importService.importCandidates(candidates))
                .thenReturn(importResult);

        AssessmentEventImportPipelineResult result =
                pipeline.importFrom(sourceAdapter);

        assertAll(
                () -> assertEquals(4, result.receivedCount()),
                () -> assertEquals(2, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(2, result.rejectedCount()),
                () -> assertEquals(
                        List.of(sourceError, importError),
                        result.errors()
                )
        );

        verify(sourceAdapter).read();
        verify(importService).importCandidates(candidates);
    }

    @Test
    void returnsSourceErrorsWithoutCallingImportService() {
        AssessmentEventImportError firstSourceError =
                mock(AssessmentEventImportError.class);

        AssessmentEventImportError secondSourceError =
                mock(AssessmentEventImportError.class);

        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                2,
                2,
                List.of(),
                List.of(firstSourceError, secondSourceError)
        );

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        AssessmentEventImportPipelineResult result =
                pipeline.importFrom(sourceAdapter);

        assertAll(
                () -> assertEquals(2, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(2, result.rejectedCount()),
                () -> assertEquals(
                        List.of(firstSourceError, secondSourceError),
                        result.errors()
                )
        );

        verify(sourceAdapter).read();
        verifyNoInteractions(importService);
    }

    @Test
    void returnsEmptyResultWhenSourceIsEmpty() {
        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                0,
                0,
                List.of(),
                List.of()
        );

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        AssessmentEventImportPipelineResult result =
                pipeline.importFrom(sourceAdapter);

        assertAll(
                () -> assertEquals(0, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        verify(sourceAdapter).read();
        verifyNoInteractions(importService);
    }

    @Test
    void combinesDuplicatesAndRejectionsAndPreservesCountInvariant() {
        AssessmentEventImportCandidate firstCandidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 5, 10, 0),
                LocalDateTime.of(2026, 10, 5, 12, 0),
                "IB028",
                null
        );

        AssessmentEventImportCandidate secondCandidate = candidate(
                3,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM_RETAKE,
                LocalDateTime.of(2026, 10, 12, 10, 0),
                LocalDateTime.of(2026, 10, 12, 12, 0),
                "IB028",
                null
        );

        AssessmentEventImportCandidate thirdCandidate = candidate(
                4,
                "test.csv",
                "BMEVIAUAC03",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 19, 10, 0),
                LocalDateTime.of(2026, 10, 19, 12, 0),
                "Q-I",
                null
        );

        AssessmentEventImportCandidate fourthCandidate = candidate(
                5,
                "test.csv",
                "BMEVIAUAC03",
                EventType.MIDTERM_RETAKE,
                LocalDateTime.of(2026, 10, 26, 10, 0),
                LocalDateTime.of(2026, 10, 26, 12, 0),
                "Q-I",
                null
        );

        AssessmentEventImportCandidate fifthCandidate = candidate(
                6,
                "test.csv",
                "BMEVIMIAA02",
                EventType.MIDTERM_SECOND_RETAKE,
                LocalDateTime.of(2026, 11, 2, 10, 0),
                LocalDateTime.of(2026, 11, 2, 12, 0),
                null,
                "https://example.com/assessment-events"
        );

        List<AssessmentEventImportCandidate> candidates =
                List.of(
                        firstCandidate,
                        secondCandidate,
                        thirdCandidate,
                        fourthCandidate,
                        fifthCandidate
                );

        AssessmentEventImportError sourceError =
                mock(AssessmentEventImportError.class);

        AssessmentEventImportError importError =
                mock(AssessmentEventImportError.class);

        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                6,
                1,
                candidates,
                List.of(sourceError)
        );

        AssessmentEventImportResult importResult =
                new AssessmentEventImportResult(
                        5,
                        2,
                        2,
                        1,
                        List.of(importError)
                );

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        when(importService.importCandidates(candidates))
                .thenReturn(importResult);

        AssessmentEventImportPipelineResult result =
                pipeline.importFrom(sourceAdapter);

        assertAll(
                () -> assertEquals(6, result.receivedCount()),
                () -> assertEquals(2, result.importedCount()),
                () -> assertEquals(2, result.duplicateCount()),
                () -> assertEquals(2, result.rejectedCount()),
                () -> assertEquals(2, result.errors().size()),
                () -> assertEquals(
                        result.receivedCount(),
                        result.importedCount()
                                + result.duplicateCount()
                                + result.rejectedCount()
                )
        );

        verify(sourceAdapter).read();
        verify(importService).importCandidates(candidates);
    }

    @Test
    void rejectsNullSourceAdapter() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> pipeline.importFrom(null)
        );

        assertEquals(
                "sourceAdapter must not be null",
                exception.getMessage()
        );

        verifyNoInteractions(sourceAdapter, importService);
    }

    @Test
    void propagatesSourceAdapterFailure() {
        SourceReadException failure =
                new SourceReadException("Could not read source");

        when(sourceAdapter.read())
                .thenThrow(failure);

        SourceReadException thrown = assertThrows(
                SourceReadException.class,
                () -> pipeline.importFrom(sourceAdapter)
        );

        assertSame(failure, thrown);

        verify(sourceAdapter).read();
        verifyNoInteractions(importService);
    }

    @Test
    void propagatesImportServiceFailure() {
        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                LocalDateTime.of(2026, 10, 12, 10, 0),
                LocalDateTime.of(2026, 10, 12, 12, 0),
                "IB028",
                null
        );

        List<AssessmentEventImportCandidate> candidates =
                List.of(candidate);

        AssessmentEventSourceReadResult sourceResult = new AssessmentEventSourceReadResult(
                1,
                0,
                candidates,
                List.of()
        );

        RuntimeException failure =
                new RuntimeException("Database failure");

        when(sourceAdapter.read())
                .thenReturn(sourceResult);

        when(importService.importCandidates(candidates))
                .thenThrow(failure);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> pipeline.importFrom(sourceAdapter)
        );

        assertSame(failure, thrown);

        verify(sourceAdapter).read();
        verify(importService).importCandidates(candidates);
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