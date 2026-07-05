package hu.regensburger.examcalendar.curriculum;

import hu.regensburger.examcalendar.program.Curriculum;
import hu.regensburger.examcalendar.subject.Subject;
import jakarta.persistence.*;

@Entity
@Table(
    name = "curriculum_subjects",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_curriculum_subjects_curriculum_id_subject_id",
            columnNames = {"curriculum_id", "subject_id"}
        )
    }
)
public class CurriculumSubject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "curriculum_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_curriculum_subjects_curriculum")
    )
    private Curriculum curriculum;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "subject_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_curriculum_subjects_subject")
    )
    private Subject subject;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "requirement_group_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_curriculum_subjects_requirement_group")
    )
    private RequirementGroup requirementGroup;

    @Column(name = "recommended_semester")
    private Integer recommendedSemester;

    @Column(name = "is_mandatory", nullable = false)
    private boolean isMandatory;

    @Enumerated(EnumType.STRING)
    @Column(name = "typical_semester")
    private TeachingSemester typicalTeachingSemester;

    protected CurriculumSubject() {
    }

    public CurriculumSubject(Curriculum curriculum, Subject subject, RequirementGroup requirementGroup, Integer recommendedSemester, boolean isMandatory, TeachingSemester typicalTeachingSemester) {
        this.curriculum = curriculum;
        this.subject = subject;
        this.requirementGroup = requirementGroup;
        this.recommendedSemester = recommendedSemester;
        this.isMandatory = isMandatory;
        this.typicalTeachingSemester = typicalTeachingSemester;
    }

    public Long getId() {
        return id;
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    public Subject getSubject() {
        return subject;
    }

    public RequirementGroup getRequirementGroup() {
        return requirementGroup;
    }

    public Integer getRecommendedSemester() {
        return recommendedSemester;
    }

    public boolean isMandatory() {
        return isMandatory;
    }

    public TeachingSemester getTypicalSemester() {
        return typicalTeachingSemester;
    }
}
