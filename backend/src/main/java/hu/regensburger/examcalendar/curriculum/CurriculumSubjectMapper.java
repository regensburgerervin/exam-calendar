package hu.regensburger.examcalendar.curriculum;

import org.springframework.stereotype.Component;

@Component
public class CurriculumSubjectMapper {

    public CurriculumSubjectItemResponse toItemResponse(CurriculumSubject curriculumSubject) {
        return new CurriculumSubjectItemResponse(
                curriculumSubject.getId(),
                curriculumSubject.getCurriculum().getId(),
                curriculumSubject.getSubject().getId(),
                curriculumSubject.getSubject().getCode(),
                curriculumSubject.getSubject().getName(),
                curriculumSubject.getSubject().getCredits(),
                curriculumSubject.getSubject().getOfferingDepartment().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getShortName(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getShortName(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getUniversity().getId(),
                curriculumSubject.getSubject().getOfferingDepartment().getFaculty().getUniversity().getShortName(),
                curriculumSubject.getRecommendedSemester(),
                curriculumSubject.isMandatory(),
                enumNameOrNull(curriculumSubject.getTypicalSemester())
        );
    }

    private String enumNameOrNull(Enum<?> value) {
        return value == null ? null : value.name();
    }
}
