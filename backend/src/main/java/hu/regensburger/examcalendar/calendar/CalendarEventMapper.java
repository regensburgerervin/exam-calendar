package hu.regensburger.examcalendar.calendar;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;

public class CalendarEventMapper {
    public CalendarEventItem toCalendarEventItem(AssessmentEvent assessmentEvent) {
        return new CalendarEventItem(
                assessmentEvent.getId(),
                assessmentEvent.getSubject().getCode(),
                assessmentEvent.getSubject().getName(),
                assessmentEvent.getEventType().toString(),
                assessmentEvent.getStartsAt(),
                assessmentEvent.getEndsAt(),
                assessmentEvent.getLocation(),
                assessmentEvent.getSourceUrl()
        );
    }
}
