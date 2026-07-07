package hu.regensburger.examcalendar.program;

import org.springframework.stereotype.Component;

@Component
public class ProgramCatalogMapper {
    public ProgramResponse toProgramResponse(StudyProgram studyProgram) {
        return new ProgramResponse(
                studyProgram.getId(),
                studyProgram.getFaculty().getId(),
                studyProgram.getFaculty().getShortName(),
                studyProgram.getFaculty().getUniversity().getId(),
                studyProgram.getFaculty().getUniversity().getShortName(),
                studyProgram.getName(),
                studyProgram.getLevel().toString(),
                studyProgram.getLanguage().toString()
        );
    }

    public CurriculumResponse toCurriculumResponse(Curriculum curriculum) {
        return new CurriculumResponse(
                curriculum.getId(),
                curriculum.getStudyProgram().getId(),
                curriculum.getStudyProgram().getName(),
                curriculum.getStudyProgram().getLevel().toString(),
                curriculum.getStudyProgram().getLanguage().toString(),
                curriculum.getStudyProgram().getFaculty().getId(),
                curriculum.getStudyProgram().getFaculty().getShortName(),
                curriculum.getStudyProgram().getFaculty().getUniversity().getId(),
                curriculum.getStudyProgram().getFaculty().getUniversity().getShortName(),
                curriculum.getName(),
                curriculum.getValidFromYear(),
                curriculum.getTotalSemesters(),
                curriculum.getSourceUrl()
        );
    }
}
