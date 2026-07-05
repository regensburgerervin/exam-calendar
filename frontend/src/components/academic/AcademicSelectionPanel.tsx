import type { ChangeEvent } from "react";

import type {
  CurriculumResponse,
  FacultyResponse,
  ProgramResponse,
  UniversityResponse,
} from "../../types/academicCatalog";
import { formatProgramLanguage, formatProgramLevel } from "../../utils/academicFormatters";

interface AcademicSelectionPanelProps {
  universities: UniversityResponse[];
  faculties: FacultyResponse[];
  programs: ProgramResponse[];
  curricula: CurriculumResponse[];

  selectedUniversityId: number | null;
  selectedFacultyId: number | null;
  selectedProgramId: number | null;
  selectedCurriculumId: number | null;

  isLoadingUniversities: boolean;
  isLoadingFaculties: boolean;
  isLoadingPrograms: boolean;
  isLoadingCurricula: boolean;

  universityErrorMessage: string | null;
  facultyErrorMessage: string | null;
  programErrorMessage: string | null;
  curriculumErrorMessage: string | null;

  onUniversityChange: (universityId: number | null) => void;
  onFacultyChange: (facultyId: number | null) => void;
  onProgramChange: (programId: number | null) => void;
  onCurriculumChange: (curriculumId: number | null) => void;
}

function readSelectedId(event: ChangeEvent<HTMLSelectElement>): number | null {
  const value = event.target.value;

  if (value === "") {
    return null;
  }

  return Number(value);
}

function AcademicSelectionPanel({
  universities,
  faculties,
  programs,
  curricula,
  selectedUniversityId,
  selectedFacultyId,
  selectedProgramId,
  selectedCurriculumId,
  isLoadingUniversities,
  isLoadingFaculties,
  isLoadingPrograms,
  isLoadingCurricula,
  universityErrorMessage,
  facultyErrorMessage,
  programErrorMessage,
  curriculumErrorMessage,
  onUniversityChange,
  onFacultyChange,
  onProgramChange,
  onCurriculumChange,
}: AcademicSelectionPanelProps) {
  return (
    <>
      {isLoadingUniversities && (
        <p className="academic-page__status">Loading universities...</p>
      )}

      {universityErrorMessage !== null && (
        <p className="academic-page__error">{universityErrorMessage}</p>
      )}

      {!isLoadingUniversities && universityErrorMessage === null && (
        <div className="academic-page__field">
          <label className="academic-page__label" htmlFor="university-select">
            University
          </label>

          <select
            id="university-select"
            className="academic-page__select"
            value={selectedUniversityId ?? ""}
            onChange={(event) => onUniversityChange(readSelectedId(event))}
          >
            <option value="">Choose a university</option>

            {universities.map((university) => (
              <option key={university.id} value={university.id}>
                {university.shortName} - {university.name}
              </option>
            ))}
          </select>
        </div>
      )}

      {selectedUniversityId !== null && (
        <div className="academic-page__field">
          <label className="academic-page__label" htmlFor="faculty-select">
            Faculty
          </label>

          {isLoadingFaculties && (
            <p className="academic-page__status">Loading faculties...</p>
          )}

          {facultyErrorMessage !== null && (
            <p className="academic-page__error">{facultyErrorMessage}</p>
          )}

          {!isLoadingFaculties && facultyErrorMessage === null && (
            <select
              id="faculty-select"
              className="academic-page__select"
              value={selectedFacultyId ?? ""}
              onChange={(event) => onFacultyChange(readSelectedId(event))}
            >
              <option value="">Choose a faculty</option>

              {faculties.map((faculty) => (
                <option key={faculty.id} value={faculty.id}>
                  {faculty.shortName} - {faculty.name}
                </option>
              ))}
            </select>
          )}
        </div>
      )}

      {selectedFacultyId !== null && (
        <div className="academic-page__field">
          <label className="academic-page__label" htmlFor="program-select">
            Program
          </label>

          {isLoadingPrograms && (
            <p className="academic-page__status">Loading programs...</p>
          )}

          {programErrorMessage !== null && (
            <p className="academic-page__error">{programErrorMessage}</p>
          )}

          {!isLoadingPrograms && programErrorMessage === null && (
            <select
              id="program-select"
              className="academic-page__select"
              value={selectedProgramId ?? ""}
              onChange={(event) => onProgramChange(readSelectedId(event))}
            >
              <option value="">Choose a program</option>

              {programs.map((program) => (
                <option key={program.id} value={program.id}>
                  {formatProgramLevel(program.level)} - {program.name} - {formatProgramLanguage(program.language)}
                </option>
              ))}
            </select>
          )}
        </div>
      )}

      {selectedProgramId !== null && (
        <div className="academic-page__field">
          <label className="academic-page__label" htmlFor="curriculum-select">
            Curriculum
          </label>

          {isLoadingCurricula && (
            <p className="academic-page__status">Loading curricula...</p>
          )}

          {curriculumErrorMessage !== null && (
            <p className="academic-page__error">{curriculumErrorMessage}</p>
          )}

          {!isLoadingCurricula && curriculumErrorMessage === null && (
            <select
              id="curriculum-select"
              className="academic-page__select"
              value={selectedCurriculumId ?? ""}
              onChange={(event) => onCurriculumChange(readSelectedId(event))}
            >
              <option value="">Choose a curriculum</option>

              {curricula.map((curriculum) => (
                <option key={curriculum.id} value={curriculum.id}>
                  {curriculum.name}
                </option>
              ))}
            </select>
          )}
        </div>
      )}
    </>
  );
}

export default AcademicSelectionPanel;
