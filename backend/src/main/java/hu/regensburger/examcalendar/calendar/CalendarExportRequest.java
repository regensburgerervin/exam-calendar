package hu.regensburger.examcalendar.calendar;

import java.util.List;

public record CalendarExportRequest (
        List<Long> assessmentEventIds,
        String calendarName
){
}
