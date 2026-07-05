package hu.regensburger.examcalendar.assessment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssessmentEventService {
    private final AssessmentEventRepository assessmentEventRepository;

    public AssessmentEventService(AssessmentEventRepository assessmentEventRepository) {
        this.assessmentEventRepository = assessmentEventRepository;
    }

    @Transactional(readOnly = true)
    public List<AssessmentEventResponse> getAssessmentEventsBySubjectIds(List<Long> subjectIds) {
        return assessmentEventRepository.findBySubject_IdIn(subjectIds)
                .stream()
                .map(this::toAssessmentEventResponse)
                .toList();
    }

    private AssessmentEventResponse toAssessmentEventResponse(AssessmentEvent assessmentEvent) {
        return new AssessmentEventResponse(
                assessmentEvent.getId(),
                assessmentEvent.getSubject().getId(),
                assessmentEvent.getSubject().getCode(),
                assessmentEvent.getSubject().getName(),
                assessmentEvent.getEventType().toString(),
                assessmentEvent.getStartsAt(),
                assessmentEvent.getEndsAt(),
                assessmentEvent.getLocation(),
                assessmentEvent.getSourceUrl(),
                assessmentEvent.isOptional(),
                assessmentEvent.isDefaultIncluded()
        );
    }
}
