package hu.regensburger.examcalendar.curriculum;

import hu.regensburger.examcalendar.program.Curriculum;
import jakarta.persistence.*;

@Entity
@Table(
    name = "requirement_groups",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_requirement_groups_curriculum_id_type",
            columnNames = {"curriculum_id", "type"}
        )
    }
)
public class RequirementGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "curriculum_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_requirement_groups_curriculum")
    )
    private Curriculum curriculum;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 255)
    private RequirementGroupType type;

    @Column(name = "min_credits")
    private Integer minCredits;

    @Column(name = "min_subjects")
    private Integer minSubjects;

    @Column(name = "max_subjects")
    private Integer maxSubjects;

    protected RequirementGroup() {
    }

    public RequirementGroup(Curriculum curriculum, String name, RequirementGroupType type, Integer minCredits, Integer minSubjects, Integer maxSubjects) {
        this.curriculum = curriculum;
        this.name = name;
        this.type = type;
        this.minCredits = minCredits;
        this.minSubjects = minSubjects;
        this.maxSubjects = maxSubjects;
    }

    public Long getId() {
        return id;
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    public String getName() {
        return name;
    }

    public RequirementGroupType getType() {
        return type;
    }

    public Integer getMinCredits() {
        return minCredits;
    }

    public Integer getMinSubjects() {
        return minSubjects;
    }

    public Integer getMaxSubjects() {
        return maxSubjects;
    }
}
