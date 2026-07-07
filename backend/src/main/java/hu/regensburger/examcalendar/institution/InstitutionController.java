package hu.regensburger.examcalendar.institution;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InstitutionController {
    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @GetMapping("/universities")
    public List<UniversityResponse> getAllUniversities() {
        return institutionService.getAllUniversities();
    }

    @GetMapping("/faculties")
    public List<FacultyResponse> getFacultiesByUniversityId(@RequestParam Long universityId) {
        return institutionService.getFacultiesByUniversityId(universityId);
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> getDepartmentsByFacultyId(@RequestParam Long facultyId) {
        return institutionService.getDepartmentsByFacultyId(facultyId);
    }
}
