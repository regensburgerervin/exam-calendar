package hu.regensburger.examcalendar.program;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
    List<Curriculum> findByStudyProgram_Id(Long programId);
}
