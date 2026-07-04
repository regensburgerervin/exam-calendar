package hu.regensburger.examcalendar.institution;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstitutionService {
    private final UniversityRepository universityRepository;
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;

    public InstitutionService(UniversityRepository universityRepository, FacultyRepository facultyRepository, DepartmentRepository departmentRepository) {
        this.universityRepository = universityRepository;
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<UniversityResponse> getAllUniversities() {
        return universityRepository.findAll()
                .stream()
                .map(this::toUniversityResponse)
                .toList();
    }

    public List<FacultyResponse> getFacultiesByUniversityId(Long universityId) {
        return facultyRepository.findByUniversity_Id(universityId)
                .stream()
                .map(this::toFacultyResponse)
                .toList();
    }

    public List<DepartmentResponse> getDepartmentsByFacultyId(Long facultyId) {
        return departmentRepository.findByFaculty_Id(facultyId)
                .stream()
                .map(this::toDepartmentResponse)
                .toList();
    }

    private UniversityResponse toUniversityResponse(University university) {
        return new UniversityResponse(
                university.getId(),
                university.getName(),
                university.getShortName()
        );
    }

    private FacultyResponse toFacultyResponse(Faculty faculty) {
        return new FacultyResponse(
                faculty.getId(),
                faculty.getUniversity().getId(),
                faculty.getName(),
                faculty.getShortName()
        );
    }

    private DepartmentResponse toDepartmentResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getFaculty().getId(),
                department.getName(),
                department.getShortName()
        );
    }
}
