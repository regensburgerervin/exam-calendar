package hu.regensburger.examcalendar.subject;

import hu.regensburger.examcalendar.institution.Department;
import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 255)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "credits", nullable = false)
    private Integer credits;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "offering_department_id",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_subjects_department"
        )
    )
    private Department offeringDepartment;

    protected Subject() {
    }

    public Subject(String code, String name, Integer credits, Department offeringDepartment) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.offeringDepartment = offeringDepartment;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Integer getCredits() {
        return credits;
    }

    public Department getOfferingDepartment() {
        return offeringDepartment;
    }
}

