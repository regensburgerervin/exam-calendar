package hu.regensburger.examcalendar.program;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProgramCatalogService {
    private final ProgramRepository programRepository;

    public ProgramCatalogService(ProgramRepository programRepository) {
        this.programRepository = programRepository;
    }

    public List<ProgramResponse> getProgramsByFacultyId(Long facultyId) {
        return programRepository.findByFaculty_Id(facultyId)
                .stream()
                .map(this::toProgramResponse)
                .toList();
    }

    private ProgramResponse toProgramResponse(StudyProgram studyProgram) {
        return new ProgramResponse(
                studyProgram.getId(),
                studyProgram.getFaculty().getId(),
                studyProgram.getName(),
                studyProgram.getLevel().toString(),
                studyProgram.getLanguage().toString()
        );
    }
}
