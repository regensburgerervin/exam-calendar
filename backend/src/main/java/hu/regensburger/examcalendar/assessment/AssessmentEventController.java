package hu.regensburger.examcalendar.assessment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AssessmentEventController {
    private final AssessmentEventService assessmentEventService;

    public AssessmentEventController(AssessmentEventService assessmentEventService) {
        this.assessmentEventService = assessmentEventService;
    }

    @GetMapping("/assessment-events")
    public List<AssessmentEventResponse> getAssessmentEventsBySubjectIds(@RequestParam List<Long> subjectIds) {
        return assessmentEventService.getAssessmentEventsBySubjectIds(subjectIds);
    }
}
