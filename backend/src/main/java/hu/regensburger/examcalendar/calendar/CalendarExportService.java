package hu.regensburger.examcalendar.calendar;

import hu.regensburger.examcalendar.assessment.AssessmentEvent;
import hu.regensburger.examcalendar.assessment.AssessmentEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class CalendarExportService {
    private final AssessmentEventRepository assessmentEventRepository;
    private final CalendarEventMapper calendarEventMapper;
    private final IcsCalendarBuilder icsCalendarBuilder;
    private final CalendarFileNameFactory calendarFileNameFactory;

    private static final String CONTENT_TYPE = "text/calendar; charset=UTF-8";

    public CalendarExportService(AssessmentEventRepository assessmentEventRepository, CalendarEventMapper calendarEventMapper, IcsCalendarBuilder icsCalendarBuilder, CalendarFileNameFactory calendarFileNameFactory) {
        this.assessmentEventRepository = assessmentEventRepository;
        this.calendarEventMapper = calendarEventMapper;
        this.icsCalendarBuilder = icsCalendarBuilder;
        this.calendarFileNameFactory = calendarFileNameFactory;
    }

    @Transactional(readOnly = true)
    public IcsFileResponse generateAssessmentEventsCalendar(CalendarExportRequest request) {
        Set<Long> assessmentEventIds = resolveUniqueAssessmentEventIds(request);

        List<AssessmentEvent> assessmentEvents = assessmentEventRepository.findByIdIn(assessmentEventIds);

        if (assessmentEvents.size() != assessmentEventIds.size()) {
            throw new IllegalArgumentException("Some selected assessment events could not be found.");
        }

        List<CalendarEventItem> calendarEventItems = assessmentEvents.stream()
                .sorted(Comparator.comparing(AssessmentEvent::getStartsAt))
                .map(calendarEventMapper::toCalendarEventItem)
                .toList();

        String icsContent = icsCalendarBuilder.buildCalendar(calendarEventItems, request.calendarName());

        return new IcsFileResponse(
                calendarFileNameFactory.createFileName(request.calendarName()),
                CONTENT_TYPE,
                icsContent.getBytes(StandardCharsets.UTF_8)
        );
    }

    private Set<Long> resolveUniqueAssessmentEventIds(CalendarExportRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Calendar export request must not be null.");
        }

        List<Long> assessmentEventIds = request.assessmentEventIds();
        if (assessmentEventIds == null) {
            throw new IllegalArgumentException("Calendar export request assessment event IDs must not be null.");
        }

        if (assessmentEventIds.isEmpty()) {
            throw new IllegalArgumentException("Calendar export request must contain assessment event IDs.");
        }

        if (assessmentEventIds.contains(null)) {
            throw new IllegalArgumentException("Assessment event IDs must not contain null values.");
        }

        return new LinkedHashSet<>(assessmentEventIds);
    }
}
