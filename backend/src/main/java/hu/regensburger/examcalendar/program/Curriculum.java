package hu.regensburger.examcalendar.program;

import jakarta.persistence.*;

@Entity
@Table(
    name = "curricula",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_curricula_program_id_valid_from_year",
            columnNames = {"program_id", "valid_from_year"}
        )
    }
)
public class Curriculum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
        name = "program_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_curricula_program")
    )
    private StudyProgram studyProgram;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "valid_from_year", nullable = false)
    private Integer validFromYear;

    @Column(name = "total_semesters", nullable = false)
    private Integer totalSemesters;

    @Column(name = "source_url", length = 2048)
    private String sourceUrl;

    protected Curriculum() {
    }

    public Curriculum(StudyProgram studyProgram, String name, Integer validFromYear, Integer totalSemesters, String sourceUrl) {
        this.studyProgram = studyProgram;
        this.name = name;
        this.validFromYear = validFromYear;
        this.totalSemesters = totalSemesters;
        this.sourceUrl = sourceUrl;
    }

    public Long getId() {
        return id;
    }

    public StudyProgram getStudyProgram() {
        return studyProgram;
    }

    public String getName() {
        return name;
    }

    public Integer getValidFromYear() {
        return validFromYear;
    }

    public Integer getTotalSemesters() {
        return totalSemesters;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }
}
