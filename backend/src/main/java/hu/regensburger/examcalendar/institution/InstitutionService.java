package hu.regensburger.examcalendar.institution;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstitutionService {
    private final UniversityRepository universityRepository;
    private final FacultyRepository facultyRepository;

    public InstitutionService(UniversityRepository universityRepository, FacultyRepository facultyRepository) {
        this.universityRepository = universityRepository;
        this.facultyRepository = facultyRepository;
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
}
