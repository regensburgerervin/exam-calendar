package hu.regensburger.examcalendar.program;

public record CurriculumResponse(
        Long id,
        Long programId,
        String programName,
        String programLevel,
        String programLanguage,
        Long facultyId,
        String facultyShortName,
        Long universityId,
        String universityShortName,
        String name,
        Integer validFromYear,
        Integer totalSemesters,
        String sourceUrl
) {
}
