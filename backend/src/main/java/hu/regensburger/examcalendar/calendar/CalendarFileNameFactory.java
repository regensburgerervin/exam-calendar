package hu.regensburger.examcalendar.calendar;

import org.springframework.stereotype.Component;

@Component
public class CalendarFileNameFactory {
    public String createFileName(String calendarName) {
        return "exam-calendar.ics";
    }
}
