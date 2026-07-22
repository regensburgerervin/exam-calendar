package hu.regensburger.examcalendar.assessment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AssessmentEventRepository extends JpaRepository<AssessmentEvent, Long> {
    List<AssessmentEvent> findBySubject_IdIn(List<Long> subjectIds);

    List<AssessmentEvent> findByIdIn(Collection<Long> assessmentEventIds);

    boolean existsBySubject_IdAndEventTypeAndStartsAtAndEndsAt(
      Long subjectId,
      EventType eventType,
      LocalDateTime startsAt,
      LocalDateTime endsAt
    );
}
