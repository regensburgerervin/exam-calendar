package hu.regensburger.examcalendar.institution;

import jakarta.persistence.*;

@Entity
@Table(
    name = "faculties",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_faculties_university_id_short_name",
                columnNames = {"university_id", "short_name"}
        )
    }
)
public class Faculty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "university_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_faculties_university")
    )
    private University university;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "short_name", nullable = false, length = 255)
    private String shortName;

    protected Faculty() {
    }

    public Faculty(University university, String name, String shortName) {
        this.university = university;
        this.name = name;
        this.shortName = shortName;
    }

    public Long getId() {
        return id;
    }

    public University getUniversity() {
        return university;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }
}
