package hu.regensburger.examcalendar.institution;

public record FacultyResponse(
        Long id,
        Long universityId,
        String universityShortName,
        String name,
        String shortName
) {
}
