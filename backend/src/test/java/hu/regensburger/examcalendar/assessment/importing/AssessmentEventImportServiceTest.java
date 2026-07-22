package hu.regensburger.examcalendar.assessment.importing;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;
import hu.regensburger.examcalendar.assessment.AssessmentEventRepository;
import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.subject.Subject;
import hu.regensburger.examcalendar.subject.SubjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssessmentEventImportServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private AssessmentEventRepository assessmentEventRepository;

    @Mock
    private AssessmentEventImportService service;

    @BeforeEach
    void setUp() {
        service = new AssessmentEventImportService(
                subjectRepository,
                assessmentEventRepository
        );
    }

    @Test
    void importsValidCandidate() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);
        LocalDateTime endsAt = startsAt.plusHours(2);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "  bmeviszaa00  ",
                EventType.MIDTERM,
                startsAt,
                endsAt,
                "  Q-I  ",
                "  https://example.com/event  "
        );

        Subject subject = existingSubject("BMEVISZAA00", 10L);

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(1, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        verify(subjectRepository).findByCode("BMEVISZAA00");

        verify(assessmentEventRepository)
                .existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
                        10L,
                        EventType.MIDTERM,
                        startsAt,
                        endsAt
                );

        ArgumentCaptor<AssessmentEvent> eventCaptor =
                ArgumentCaptor.forClass(AssessmentEvent.class);

        verify(assessmentEventRepository).save(eventCaptor.capture());

        AssessmentEvent savedEvent = eventCaptor.getValue();

        assertAll(
                () -> assertSame(subject, savedEvent.getSubject()),
                () -> assertEquals(EventType.MIDTERM, savedEvent.getEventType()),
                () -> assertEquals(startsAt, savedEvent.getStartsAt()),
                () -> assertEquals(endsAt, savedEvent.getEndsAt()),
                () -> assertEquals("Q-I", savedEvent.getLocation()),
                () -> assertEquals(
                        "https://example.com/event",
                        savedEvent.getSourceUrl()
                ),
                () -> assertFalse(savedEvent.isOptional()),
                () -> assertTrue(savedEvent.isDefaultIncluded())
        );
    }

    @Test
    void allowsCandidateWithoutEndTime() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.ASSIGNMENT_DEADLINE,
                startsAt,
                null,
                null,
                null
        );

        existingSubject("BMEVISZAA00", 10L);

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(1, result.importedCount()),
                () -> assertEquals(0, result.rejectedCount())
        );

        ArgumentCaptor<AssessmentEvent> eventCaptor =
                ArgumentCaptor.forClass(AssessmentEvent.class);

        verify(assessmentEventRepository).save(eventCaptor.capture());

        assertNull(eventCaptor.getValue().getEndsAt());
        assertNull(eventCaptor.getValue().getLocation());
        assertNull(eventCaptor.getValue().getSourceUrl());
    }

    @Test
    void rejectsCandidateWithMissingRequiredValue() {
        AssessmentEventImportCandidate candidate = candidate(
                2,
                " ",
                " ",
                null,
                null,
                null,
                null,
                null
        );

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(1, result.rejectedCount()),
                () -> assertEquals(4, result.errors().size())
        );

        assertTrue(result.errors().stream().allMatch(
                error -> error.code()
                        == AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE
        ));

        Set<String> invalidFields = result.errors()
                .stream()
                .map(AssessmentEventImportError::fieldName)
                .collect(Collectors.toSet());

        assertEquals(
                Set.of("sourceName", "subjectCode", "eventType", "startsAt"),
                invalidFields
        );

        verifyNoInteractions(
                subjectRepository,
                assessmentEventRepository
        );
    }

    @Test
    void rejectsCandidateWhenEndTimeIsNotAfterStartTime() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                startsAt,
                startsAt,
                null,
                null
        );

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(1, result.rejectedCount()),
                () -> assertEquals(1, result.errors().size()),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.INVALID_TIME_RANGE,
                        result.errors().getFirst().code()
                ),
                () -> assertEquals(
                        "endsAt",
                        result.errors().getFirst().fieldName()
                )
        );

        verifyNoInteractions(
                subjectRepository,
                assessmentEventRepository
        );
    }

    @Test
    void rejectsCandidateWhenSubjectDoesNotExist() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                " unknown101 ",
                EventType.MIDTERM,
                startsAt,
                startsAt.plusHours(2),
                null,
                null
        );

        when(subjectRepository.findByCode("UNKNOWN101"))
                .thenReturn(Optional.empty());

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(1, result.rejectedCount()),
                () -> assertEquals(1, result.errors().size()),
                () -> assertEquals(
                        AssessmentEventImportErrorCode.SUBJECT_NOT_FOUND,
                        result.errors().getFirst().code()
                )
        );

        verify(subjectRepository).findByCode("UNKNOWN101");
        verifyNoInteractions(assessmentEventRepository);
    }

    @Test
    void skipsCandidateWhenEventAlreadyExists() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);
        LocalDateTime endsAt = startsAt.plusHours(2);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                startsAt,
                endsAt,
                null,
                null
        );

        existingSubject("BMEVISZAA00", 10L);

        when(assessmentEventRepository
                .existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
                        10L,
                        EventType.MIDTERM,
                        startsAt,
                        endsAt
                ))
                .thenReturn(true);

        AssessmentEventImportResult result =
                service.importCandidates(List.of(candidate));

        assertAll(
                () -> assertEquals(1, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(1, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        verify(assessmentEventRepository, never())
                .save(any(AssessmentEvent.class));
    }

    @Test
    void returnsCorrectCountsForMixedBatch() {
        LocalDateTime validStart =
                LocalDateTime.of(2026, 10, 12, 10, 0);
        LocalDateTime duplicateStart =
                LocalDateTime.of(2026, 10, 19, 10, 0);

        LocalDateTime validEnd = validStart.plusHours(2);
        LocalDateTime duplicateEnd = duplicateStart.plusHours(2);

        AssessmentEventImportCandidate valid = candidate(
                2,
                "test.csv",
                "bmeviszaa00",
                EventType.MIDTERM,
                validStart,
                validEnd,
                null,
                null
        );

        AssessmentEventImportCandidate duplicate = candidate(
                3,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                duplicateStart,
                duplicateEnd,
                null,
                null
        );

        AssessmentEventImportCandidate invalid = candidate(
                4,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM,
                null,
                null,
                null,
                null
        );

        AssessmentEventImportCandidate unknown = candidate(
                5,
                "test.csv",
                "UNKNOWN101",
                EventType.MIDTERM,
                validStart,
                validEnd,
                null,
                null
        );

        existingSubject("BMEVISZAA00", 10L);

        when(subjectRepository.findByCode("UNKNOWN101"))
                .thenReturn(Optional.empty());

        when(assessmentEventRepository
                .existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
                        10L,
                        EventType.MIDTERM,
                        validStart,
                        validEnd
                ))
                .thenReturn(false);

        when(assessmentEventRepository
                .existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
                        10L,
                        EventType.MIDTERM,
                        duplicateStart,
                        duplicateEnd
                ))
                .thenReturn(true);


        AssessmentEventImportResult result = service.importCandidates(
                List.of(valid, duplicate, invalid, unknown)
        );

        assertAll(
                () -> assertEquals(4, result.receivedCount()),
                () -> assertEquals(1, result.importedCount()),
                () -> assertEquals(1, result.duplicateCount()),
                () -> assertEquals(2, result.rejectedCount()),
                () -> assertEquals(2, result.errors().size())
        );

        Set<AssessmentEventImportErrorCode> errorCodes = result.errors()
                .stream()
                .map(AssessmentEventImportError::code)
                .collect(Collectors.toSet());

        assertEquals(
                Set.of(
                        AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                        AssessmentEventImportErrorCode.SUBJECT_NOT_FOUND
                ),
                errorCodes
        );

        verify(subjectRepository, times(2))
                .findByCode("BMEVISZAA00");
        verify(subjectRepository).findByCode("UNKNOWN101");
        verify(assessmentEventRepository, times(1))
                .save(any(AssessmentEvent.class));
    }

    @Test
    void appliesSecondRetakeInclusionDefaults() {
        LocalDateTime startsAt =
                LocalDateTime.of(2026, 10, 12, 10, 0);

        AssessmentEventImportCandidate candidate = candidate(
                2,
                "test.csv",
                "BMEVISZAA00",
                EventType.MIDTERM_SECOND_RETAKE,
                startsAt,
                startsAt.plusHours(2),
                null,
                null
        );

        existingSubject("BMEVISZAA00", 10L);

        service.importCandidates(List.of(candidate));

        ArgumentCaptor<AssessmentEvent> eventCaptor =
                ArgumentCaptor.forClass(AssessmentEvent.class);

        verify(assessmentEventRepository).save(eventCaptor.capture());

        AssessmentEvent event = eventCaptor.getValue();

        assertTrue(event.isOptional());
        assertFalse(event.isDefaultIncluded());
    }

    @Test
    void rejectsNullCandidateList() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> service.importCandidates(null)
        );

        assertEquals(
                "candidates must not be null",
                exception.getMessage()
        );

        verifyNoInteractions(
                subjectRepository,
                assessmentEventRepository
        );
    }

    @Test
    void returnsZeroCountsForEmptyList() {
        AssessmentEventImportResult result =
                service.importCandidates(List.of());

        assertAll(
                () -> assertEquals(0, result.receivedCount()),
                () -> assertEquals(0, result.importedCount()),
                () -> assertEquals(0, result.duplicateCount()),
                () -> assertEquals(0, result.rejectedCount()),
                () -> assertTrue(result.errors().isEmpty())
        );

        verifyNoInteractions(
                subjectRepository,
                assessmentEventRepository
        );
    }


    private AssessmentEventImportCandidate candidate(
            int row,
            String sourceName,
            String subjectCode,
            EventType eventType,
            LocalDateTime startsAt,
            LocalDateTime endsAt,
            String location,
            String sourceUrl
    ) {
        return new AssessmentEventImportCandidate(
                row,
                sourceName,
                subjectCode,
                eventType,
                startsAt,
                endsAt,
                location,
                sourceUrl
        );
    }

    private Subject existingSubject(String normalizedCode, long id) {
        Subject subject = mock(Subject.class);

        when(subject.getId()).thenReturn(id);
        when(subjectRepository.findByCode(normalizedCode))
                .thenReturn(Optional.of(subject));

        return subject;
    }
}
