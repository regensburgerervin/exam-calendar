package hu.regensburger.examcalendar.institution;

public record DepartmentResponse(
    Long id,
    Long facultyId,
    String name,
    String shortName
){
}
