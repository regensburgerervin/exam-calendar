package hu.regensburger.examcalendar.curriculum;

public record CurriculumSubjectItemResponse(
        Long curriculumSubjectId,
        Long curriculumId,
        Long subjectId,
        String subjectCode,
        String subjectName,
        Integer credits,
        Long offeringDepartmentId,
        String offeringDepartmentShortName,
        Long offeringFacultyId,
        String offeringFacultyShortName,
        Long offeringUniversityId,
        String offeringUniversityShortName,
        Integer recommendedSemester,
        boolean mandatory,
        String typicalSemester
) {
}
