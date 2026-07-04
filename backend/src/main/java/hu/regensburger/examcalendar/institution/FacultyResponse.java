package hu.regensburger.examcalendar.institution;

public record FacultyResponse(
        Long id,
        Long universityId,
        String name,
        String shortName
) {
}
