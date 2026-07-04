package hu.regensburger.examcalendar.program;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramRepository extends JpaRepository<StudyProgram, Long> {
    List<StudyProgram> findByFaculty_Id(Long facultyId);
}
