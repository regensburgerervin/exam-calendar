package hu.regensburger.examcalendar.calendar;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calendar-export")
public class CalendarExportController {

    private final CalendarExportService calendarExportService;

    public CalendarExportController(CalendarExportService calendarExportService) {
        this.calendarExportService = calendarExportService;
    }

    @PostMapping("/ics")
    public ResponseEntity<byte[]> exportAssessmentEventsAsIcs(
            @RequestBody CalendarExportRequest request
    ) {
        IcsFileResponse fileResponse = calendarExportService.generateAssessmentEventsCalendar(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, fileResponse.contentType())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileResponse.filename() + "\""
                )
                .body(fileResponse.content());
    }
}
