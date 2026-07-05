package hu.regensburger.examcalendar.assessment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentEventRepository extends JpaRepository<AssessmentEvent, Long> {
    List<AssessmentEvent> findBySubject_IdIn(List<Long> subjectIds);
}
