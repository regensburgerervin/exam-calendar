package hu.regensburger.examcalendar.program;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProgramCatalogService {
    private final ProgramRepository programRepository;
    private final CurriculumRepository curriculumRepository;
    private final ProgramCatalogMapper programCatalogMapper;

    public ProgramCatalogService(ProgramRepository programRepository, CurriculumRepository curriculumRepository, ProgramCatalogMapper programCatalogMapper) {
        this.programRepository = programRepository;
        this.curriculumRepository = curriculumRepository;
        this.programCatalogMapper = programCatalogMapper;
    }

    @Transactional(readOnly = true)
    public List<ProgramResponse> getProgramsByFacultyId(Long facultyId) {
        return programRepository.findByFaculty_Id(facultyId)
                .stream()
                .map(programCatalogMapper::toProgramResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CurriculumResponse> getCurriculumsByStudyProgramId(Long studyProgramId) {
        return curriculumRepository.findByStudyProgram_Id(studyProgramId)
                .stream()
                .map(programCatalogMapper::toCurriculumResponse)
                .toList();
    }
}
