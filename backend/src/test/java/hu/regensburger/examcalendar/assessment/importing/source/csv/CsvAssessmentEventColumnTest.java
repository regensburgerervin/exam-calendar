package hu.regensburger.examcalendar.assessment.importing.source.csv;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CsvAssessmentEventColumnTest {

    @Test
    void exposesExternalHeaderName() {
        assertEquals("subjectCode", CsvAssessmentEventColumn.SUBJECT_CODE.header());
    }

    @Test
    void returnsOnlyRequiredHeaders() {
        Set<String> requiredHeaders = Set.of(
                "subjectCode",
                "eventType",
                "startsAt"
        );
    }
}
