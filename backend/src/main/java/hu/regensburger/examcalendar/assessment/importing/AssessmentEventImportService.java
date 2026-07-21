package hu.regensburger.examcalendar.assessment.importing;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;
import hu.regensburger.examcalendar.assessment.AssessmentEventRepository;
import hu.regensburger.examcalendar.assessment.EventType;
import hu.regensburger.examcalendar.subject.Subject;
import hu.regensburger.examcalendar.subject.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AssessmentEventImportService {
    private final SubjectRepository subjectRepository;
    private final AssessmentEventRepository assessmentEventRepository;

    public AssessmentEventImportService(SubjectRepository subjectRepository, AssessmentEventRepository assessmentEventRepository) {
        this.subjectRepository = subjectRepository;
        this.assessmentEventRepository = assessmentEventRepository;
    }

    @Transactional
    public AssessmentEventImportResult importCandidates(
        List<AssessmentEventImportCandidate> candidates
    ) {
        Objects.requireNonNull(candidates, "candidates must not be null");

        if (candidates.isEmpty()) {
            return new AssessmentEventImportResult(
                    0,
                    0,
                    0,
                    0,
                    Collections.emptyList()
            );
        }

        int receivedCount = candidates.size();
        int importedCount = 0;
        int duplicateCount = 0;
        int rejectedCount = 0;

        List<AssessmentEventImportError> errors = new ArrayList<>();

        for (AssessmentEventImportCandidate candidate : candidates) {
            List<AssessmentEventImportError> candidateErrors = validate(candidate);

            if (!candidateErrors.isEmpty()) {
                errors.addAll(candidateErrors);
                rejectedCount++;
                continue;
            }

            String normalizedSubjectCode = normalizeSubjectCode(candidate.subjectCode());
            Optional<Subject> subjectResult = subjectRepository.findByCode(normalizedSubjectCode);

            if (subjectResult.isEmpty()) {
                errors.add(new AssessmentEventImportError(
                        candidate.sourceRowNumber(),
                        candidate.sourceName(),
                        candidate.subjectCode(),
                        AssessmentEventImportErrorCode.SUBJECT_NOT_FOUND,
                        "subjectCode",
                        "No subject was found for the supplied code"
                ));
                rejectedCount++;
                continue;
            }

            Subject subject = subjectResult.get();

            if (isDuplicate(subject, candidate)) {
                duplicateCount++;
                continue;
            }

            AssessmentEvent event = toEntity(subject, candidate);

            assessmentEventRepository.save(event);

            importedCount++;
        }

        return new AssessmentEventImportResult(
                receivedCount,
                importedCount,
                duplicateCount,
                rejectedCount,
                List.copyOf(errors)
        );
    }

    private List<AssessmentEventImportError> validate(
            AssessmentEventImportCandidate candidate
    ) {
        List<AssessmentEventImportError> errors = new ArrayList<>();

        if (candidate.subjectCode() == null || candidate.subjectCode().isBlank()) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                    "subjectCode",
                    "Subject code is required"
            ));
        }

        if (candidate.sourceName() == null || candidate.sourceName().isBlank()) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                    "sourceName",
                    "Source name is required"
            ));
        }

        if (candidate.eventType() == null) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                    "eventType",
                    "Event type is required"
            ));
        }

        if (candidate.startsAt() == null) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.MISSING_REQUIRED_VALUE,
                    "startsAt",
                    "Start time is required"
            ));
        }

        if (candidate.startsAt() != null && candidate.endsAt() != null && !candidate.endsAt().isAfter(candidate.startsAt())) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.INVALID_TIME_RANGE,
                    "endsAt",
                    "Ending time must be after start time"
            ));
        }

        String normalizedLocation = normalizeOptionalText(candidate.location());

        if (normalizedLocation != null && normalizedLocation.length() > 255) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.VALUE_TOO_LONG,
                    "location",
                    "Location must be at most 255 characters long"
            ));
        }

        String normalizedSourceUrl = normalizeOptionalText(candidate.sourceUrl());

        if (normalizedSourceUrl != null && normalizedSourceUrl.length() > 2048) {
            errors.add(new AssessmentEventImportError(
                    candidate.sourceRowNumber(),
                    candidate.sourceName(),
                    candidate.subjectCode(),
                    AssessmentEventImportErrorCode.VALUE_TOO_LONG,
                    "sourceUrl",
                    "Source url must be at most 2048 characters long"
            ));
        }


        return errors;
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String normalizeSubjectCode(String subjectCode) {
        return subjectCode
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    private boolean isDuplicate(
            Subject subject,
            AssessmentEventImportCandidate candidate
    ) {
        return assessmentEventRepository.existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
                subject.getId(),
                candidate.eventType(),
                candidate.startsAt(),
                candidate.endsAt()
        );
    }

    private AssessmentEvent toEntity(
            Subject subject,
            AssessmentEventImportCandidate candidate
    ) {
        String location = normalizeOptionalText(candidate.location());

        String sourceUrl = normalizeOptionalText(candidate.sourceUrl());

        boolean optional = isOptional(candidate.eventType());

        boolean defaultIncluded = isDefaultIncluded(candidate.eventType());

        return new AssessmentEvent(
                subject,
                candidate.eventType(),
                candidate.startsAt(),
                candidate.endsAt(),
                location,
                sourceUrl,
                optional,
                defaultIncluded
        );
    }

    private boolean isOptional(EventType eventType) {
        return eventType == EventType.MIDTERM_SECOND_RETAKE;
    }

    private boolean isDefaultIncluded(EventType eventType) {
        return eventType != EventType.MIDTERM_SECOND_RETAKE;
    }
}
