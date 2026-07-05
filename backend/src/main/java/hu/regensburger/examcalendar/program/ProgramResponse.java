package hu.regensburger.examcalendar.program;

public record ProgramResponse(
        Long id,
        Long facultyId,
        String facultyShortName,
        Long universityId,
        String universityShortName,
        String name,
        String level,
        String language
) {
}
