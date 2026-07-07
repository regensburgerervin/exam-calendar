package hu.regensburger.examcalendar.calendar;

public record IcsFileResponse(
        String filename,
        String contentType,
        byte[] content
) {
}
