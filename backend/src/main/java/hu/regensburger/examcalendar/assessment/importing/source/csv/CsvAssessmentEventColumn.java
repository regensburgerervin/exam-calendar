package hu.regensburger.examcalendar.assessment.importing.source.csv;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum CsvAssessmentEventColumn {

    SUBJECT_CODE("subjectCode", true),
    EVENT_TYPE("eventType", true),
    STARTS_AT("startsAt", true),
    ENDS_AT("endsAt", false),
    LOCATION("location", false),
    SOURCE_URL("sourceUrl", false);

    private final String header;
    private final boolean required;

    CsvAssessmentEventColumn(String header, boolean required) {
        this.header = header;
        this.required = required;
    }

    String header() {
        return header;
    }

    boolean required() {
        return required;
    }

    static Set<String> requiredHeaders() {
        return Arrays.stream(values())
                .filter(CsvAssessmentEventColumn::required)
                .filter(column -> column.required())
                .map(CsvAssessmentEventColumn::header)
                .collect(Collectors.toUnmodifiableSet());
    }
}
