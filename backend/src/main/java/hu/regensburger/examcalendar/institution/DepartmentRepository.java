package hu.regensburger.examcalendar.institution;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByFaculty_Id(Long facultyId);
}
