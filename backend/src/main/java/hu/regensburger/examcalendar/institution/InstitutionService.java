package hu.regensburger.examcalendar.institution;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstitutionService {
    private final UniversityRepository universityRepository;


    public InstitutionService(UniversityRepository universityRepository) {
        this.universityRepository = universityRepository;
    }

    private UniversityResponse universityToResponse(University university) {
        return new UniversityResponse(
                university.getId(),
                university.getName(),
                university.getShortName()
        );
    }

    public List<UniversityResponse> getAllUniversities() {
        return universityRepository.findAll()
                .stream()
                .map(this::universityToResponse)
                .toList();
    }


}
