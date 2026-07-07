package hu.regensburger.examcalendar.institution;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InstitutionService {
    private final UniversityRepository universityRepository;
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final InstitutionMapper institutionMapper;

    public InstitutionService(UniversityRepository universityRepository, FacultyRepository facultyRepository, DepartmentRepository departmentRepository, InstitutionMapper institutionMapper) {
        this.universityRepository = universityRepository;
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
        this.institutionMapper = institutionMapper;
    }

    @Transactional(readOnly = true)
    public List<UniversityResponse> getAllUniversities() {
        return universityRepository.findAll()
                .stream()
                .map(institutionMapper::toUniversityResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FacultyResponse> getFacultiesByUniversityId(Long universityId) {
        return facultyRepository.findByUniversity_Id(universityId)
                .stream()
                .map(institutionMapper::toFacultyResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartmentsByFacultyId(Long facultyId) {
        return departmentRepository.findByFaculty_Id(facultyId)
                .stream()
                .map(institutionMapper::toDepartmentResponse)
                .toList();
    }
}
