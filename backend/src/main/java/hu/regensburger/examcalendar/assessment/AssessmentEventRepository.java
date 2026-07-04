package hu.regensburger.examcalendar.assessment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentEventRepository extends JpaRepository<AssessmentEvent, Long> {
}
