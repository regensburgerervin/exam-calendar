package hu.regensburger.examcalendar.program;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProgramCatalogController {
    private final ProgramCatalogService programCatalogService;

    public ProgramCatalogController(ProgramCatalogService programCatalogService) {
        this.programCatalogService = programCatalogService;
    }

    @GetMapping("/programs")
    public List<ProgramResponse> getProgramsByFacultyId(@RequestParam Long facultyId) {
        return programCatalogService.getProgramsByFacultyId(facultyId);
    }

    @GetMapping("/curricula")
    public List<CurriculumResponse> getCurriculumsByStudyProgramId(@RequestParam Long studyProgramId) {
        return programCatalogService.getCurriculumsByStudyProgramId(studyProgramId);
    }
}
