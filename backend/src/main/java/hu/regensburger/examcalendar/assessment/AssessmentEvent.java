package hu.regensburger.examcalendar.assessment;

import hu.regensburger.examcalendar.subject.Subject;
import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "assessment_events")
public class AssessmentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "subject_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_assessment_events_subject")
    )
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 255)
    private EventType eventType;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "source_url", length = 2048)
    private String sourceUrl;

    @Column(name = "is_optional", nullable = false)
    private boolean isOptional;

    @Column(name = "default_included", nullable = false)
    private boolean isDefaultIncluded;

    protected AssessmentEvent() {
    }

    public AssessmentEvent(Subject subject, EventType eventType, LocalDateTime startsAt, LocalDateTime endsAt, String location, String sourceUrl, boolean isOptional, boolean isDefaultIncluded) {
        this.subject = subject;
        this.eventType = eventType;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.location = location;
        this.sourceUrl = sourceUrl;
        this.isOptional = isOptional;
        this.isDefaultIncluded = isDefaultIncluded;
    }

    public Long getId() {
        return id;
    }

    public Subject getSubject() {
        return subject;
    }

    public EventType getEventType() {
        return eventType;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public String getLocation() {
        return location;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public boolean isOptional() {
        return isOptional;
    }

    public boolean isDefaultIncluded() {
        return isDefaultIncluded;
    }
}
