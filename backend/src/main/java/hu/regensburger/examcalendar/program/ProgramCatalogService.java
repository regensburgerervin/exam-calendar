package hu.regensburger.examcalendar.program;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProgramCatalogService {
    private final ProgramRepository programRepository;
    private final CurriculumRepository curriculumRepository;

    public ProgramCatalogService(ProgramRepository programRepository, CurriculumRepository curriculumRepository) {
        this.programRepository = programRepository;
        this.curriculumRepository = curriculumRepository;
    }

    public List<ProgramResponse> getProgramsByFacultyId(Long facultyId) {
        return programRepository.findByFaculty_Id(facultyId)
                .stream()
                .map(this::toProgramResponse)
                .toList();
    }

    public List<CurriculumResponse> getCurriculumsByStudyProgramId(Long studyProgramId) {
        return curriculumRepository.findByStudyProgram_Id(studyProgramId)
                .stream()
                .map(this::toCurriculumResponse)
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

    private CurriculumResponse toCurriculumResponse(Curriculum curriculum) {
        return new CurriculumResponse(
                curriculum.getId(),
                curriculum.getStudyProgram().getId(),
                curriculum.getName(),
                curriculum.getValidFromYear(),
                curriculum.getTotalSemesters(),
                curriculum.getSourceUrl()
        );
    }
}
