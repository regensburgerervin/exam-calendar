package hu.regensburger.examcalendar.curriculum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CurriculumCatalogController {

    private final CurriculumCatalogService curriculumCatalogService;

    public CurriculumCatalogController(CurriculumCatalogService curriculumCatalogService) {
        this.curriculumCatalogService = curriculumCatalogService;
    }

    @GetMapping("/curricula/{curriculumId}/subjects")
    public List<CurriculumSubjectGroupResponse> getSubjectsByCurriculumId(
            @PathVariable Long curriculumId
    ) {
        return curriculumCatalogService.getSubjectsByCurriculumId(curriculumId);
    }
}
