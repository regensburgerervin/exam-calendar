package hu.regensburger.examcalendar.institution;

import org.springframework.stereotype.Component;

@Component
public class InstitutionMapper {

    public UniversityResponse toUniversityResponse(University university) {
        return new UniversityResponse(
                university.getId(),
                university.getName(),
                university.getShortName()
        );
    }

    public FacultyResponse toFacultyResponse(Faculty faculty) {
        return new FacultyResponse(
                faculty.getId(),
                faculty.getUniversity().getId(),
                faculty.getUniversity().getShortName(),
                faculty.getName(),
                faculty.getShortName()
        );
    }

    public DepartmentResponse toDepartmentResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getFaculty().getId(),
                department.getFaculty().getShortName(),
                department.getFaculty().getUniversity().getId(),
                department.getFaculty().getUniversity().getShortName(),
                department.getName(),
                department.getShortName()
        );
    }
}
