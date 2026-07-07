package hu.regensburger.examcalendar.assessment;

import org.springframework.stereotype.Component;

@Component
public class AssessmentEventMapper {
    public AssessmentEventResponse toAssessmentEventResponse(AssessmentEvent assessmentEvent) {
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
