package hu.regensburger.examcalendar.calendar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/test-data/academic-catalog-test-data.sql")
class CalendarExportControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exportAssessmentEventsAsIcs_shouldReturnDownloadableIcsFile() throws Exception {
        String requestBody = """
                {
                  "assessmentEventIds": [-8001],
                  "calendarName": "Exam Calendar"
                }
                """;

        mockMvc.perform(
                        post("/api/calendar-export/ics")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.valueOf("text/calendar"))
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/calendar")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("exam-calendar.ics")))
                .andExpect(content().string(containsString("BEGIN:VCALENDAR")))
                .andExpect(content().string(containsString("BEGIN:VEVENT")))
                .andExpect(content().string(containsString("UID:assessment-event--8001@exam-calendar.local")))
                .andExpect(content().string(containsString("TEST101")))
                .andExpect(content().string(containsString("Test Databases")))
                .andExpect(content().string(containsString("Midterm")))
                .andExpect(content().string(containsString("Test Building A")))
                .andExpect(content().string(containsString("END:VEVENT")))
                .andExpect(content().string(containsString("END:VCALENDAR")));
    }

    @Test
    void exportAssessmentEventsAsIcs_shouldReturnMultipleAssessmentEvents() throws Exception {
        String requestBody = """
                {
                  "assessmentEventIds": [-8001, -8003],
                  "calendarName": "Exam Calendar"
                }
                """;

        mockMvc.perform(
                        post("/api/calendar-export/ics")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.valueOf("text/calendar"))
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/calendar")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(content().string(containsString("BEGIN:VCALENDAR")))
                .andExpect(content().string(containsString("BEGIN:VEVENT")))
                .andExpect(content().string(containsString("Test Databases")))
                .andExpect(content().string(containsString("Test Software Engineering")))
                .andExpect(content().string(containsString("Midterm")))
                .andExpect(content().string(containsString("Final exam")))
                .andExpect(content().string(containsString("END:VCALENDAR")));
    }
}