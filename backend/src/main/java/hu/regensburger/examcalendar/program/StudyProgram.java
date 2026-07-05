package hu.regensburger.examcalendar.program;

import hu.regensburger.examcalendar.institution.Faculty;
import jakarta.persistence.*;

@Entity
@Table(
    name = "programs",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_programs_faculty_id_name_level_language",
                columnNames = {"faculty_id", "name", "level", "language"}
        )
    }
)
public class StudyProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "faculty_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_programs_faculty")
    )
    private Faculty faculty;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 255)
    private ProgramLevel level;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 255)
    private ProgramLanguage language;

    protected StudyProgram() {
    }

    public StudyProgram(Faculty faculty, String name, ProgramLevel level, ProgramLanguage language) {
        this.faculty = faculty;
        this.name = name;
        this.level = level;
        this.language = language;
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

    public ProgramLevel getLevel() {
        return level;
    }

    public ProgramLanguage getLanguage() {
        return language;
    }
}
