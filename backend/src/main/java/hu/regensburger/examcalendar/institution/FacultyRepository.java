package hu.regensburger.examcalendar.institution;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    List<Faculty> findByUniversity_Id(Long universityId);
}
