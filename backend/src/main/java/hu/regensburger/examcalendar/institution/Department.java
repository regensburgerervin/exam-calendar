package hu.regensburger.examcalendar.institution;

import jakarta.persistence.*;

@Entity
@Table(
        name = "departments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_departments_faculty_id_short_name",
                        columnNames = {"faculty_id", "short_name"}
                )
        }
)
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "faculty_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_departments_faculty")
    )
    private Faculty faculty;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "short_name", nullable = false, length = 255)
    private String shortName;

    protected Department() {
    }

    public Department(Faculty faculty, String name, String shortName) {
        this.faculty = faculty;
        this.name = name;
        this.shortName = shortName;
    }

    public Long getId() {
        return id;
    }

    public Faculty getFaculty() {
        return faculty;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }
}
