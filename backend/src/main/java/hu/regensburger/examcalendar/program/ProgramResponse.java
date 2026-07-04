package hu.regensburger.examcalendar.program;

public record ProgramResponse(
        Long id,
        Long facultyId,
        String name,
        String level,
        String language
) {
}
