package hu.regensburger.examcalendar.curriculum;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculumSubjectRepository extends JpaRepository<CurriculumSubject, Long> {
    List<CurriculumSubject> findByCurriculum_Id(Long curriculumId);
}
