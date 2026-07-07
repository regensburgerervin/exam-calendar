package hu.regensburger.examcalendar.assessment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssessmentEventService {
    private final AssessmentEventRepository assessmentEventRepository;
    private final AssessmentEventMapper assessmentEventMapper;

    public AssessmentEventService(AssessmentEventRepository assessmentEventRepository, AssessmentEventMapper assessmentEventMapper) {
        this.assessmentEventRepository = assessmentEventRepository;
        this.assessmentEventMapper = assessmentEventMapper;
    }

    @Transactional(readOnly = true)
    public List<AssessmentEventResponse> getAssessmentEventsBySubjectIds(List<Long> subjectIds) {
        return assessmentEventRepository.findBySubject_IdIn(subjectIds)
                .stream()
                .map(assessmentEventMapper::toAssessmentEventResponse)
                .toList();
    }
}
