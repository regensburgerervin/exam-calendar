package hu.regensburger.examcalendar.program;

public record CurriculumResponse(
        Long id,
        Long programId,
        String name,
        Integer validFromYear,
        Integer totalSemesters,
        String sourceUrl
) {
}
