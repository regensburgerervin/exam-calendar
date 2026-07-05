package hu.regensburger.examcalendar.institution;

public record DepartmentResponse(
    Long id,
    Long facultyId,
    String facultyShortName,
    Long universityId,
    String universityShortName,
    String name,
    String shortName
){
}
