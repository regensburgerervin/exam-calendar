package hu.regensburger.examcalendar.curriculum;

public record CurriculumSubjectItemResponse(
        Long curriculumSubject,
        Long subjectId,
        String subjectCode,
        String subjectName,
        Integer credits,
        Long offeringDepartmentId,
        String offeringDepartmentShortName,
        Integer recommendedSemester,
        boolean mandatory,
        String typicalSemester
) {
}
