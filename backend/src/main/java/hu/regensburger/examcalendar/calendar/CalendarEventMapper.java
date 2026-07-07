package hu.regensburger.examcalendar.calendar;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;
import org.springframework.stereotype.Component;

@Component
public class CalendarEventMapper {
    public CalendarEventItem toCalendarEventItem(AssessmentEvent assessmentEvent) {
        if (assessmentEvent == null) {
            throw new IllegalArgumentException("Assessment event must not be null.");
        }

        if (assessmentEvent.getSubject() == null) {
            throw new IllegalArgumentException("Assessment event's subject must not be null.");
        }

        return new CalendarEventItem(
                assessmentEvent.getId(),
                assessmentEvent.getSubject().getCode(),
                assessmentEvent.getSubject().getName(),
                assessmentEvent.getEventType().name(),
                assessmentEvent.getStartsAt(),
                assessmentEvent.getEndsAt(),
                assessmentEvent.getLocation(),
                assessmentEvent.getSourceUrl()
        );
    }
}
