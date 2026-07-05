import { useEffect, useState } from "react";

import { getCurriculaByProgram, getFacultiesByUniversity, getProgramsByFaculty, getUniversities } from "../../api/academicCatalogApi";
import { type CurriculumResponse, type FacultyResponse, type ProgramResponse, type UniversityResponse } from "../../types/academicCatalog";

import "./AcademicCatalogPage.css";

function AcademicCatalogPage() {
  const [universities, setUniversities] = useState<UniversityResponse[]>([]);
  const [selectedUniversityId, setSelectedUniversityId] = useState<number | null>(null);
  const [isLoadingUniversities, setIsLoadingUniversities] = useState<boolean>(true);
  const [universityErrorMessage, setUniversityErrorMessage] = useState<string | null>(null);

  const [faculties, setFaculties] = useState<FacultyResponse[]>([]);
  const [selectedFacultyId, setSelectedFacultyId] = useState<number | null>(null);
  const [isLoadingFaculties, setIsLoadingFaculties] = useState<boolean>(false);
  const [facultyErrorMessage, setFacultyErrorMessage] = useState<string | null>(null);

  const [programs, setPrograms] = useState<ProgramResponse[]>([]);
  const [selectedProgramId, setSelectedProgramId] = useState<number | null>(null);
  const [isLoadingPrograms, setIsLoadingPrograms] = useState<boolean>(false);
  const [programErrorMessage, setProgramErrorMessage] = useState<string | null>(null);

  const [curricula, setCurricula] = useState<CurriculumResponse[]>([]);
  const [selectedCurriculumId, setSelectedCurriculumId] = useState<number | null>(null);
  const [isLoadingCurricula, setIsLoadingCurricula] = useState<boolean>(false);
  const [curriculumErrorMessage, setCurriculumErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    getUniversities()
      .then((loadedUniversities) => {
        setUniversities(loadedUniversities);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setUniversityErrorMessage(error.message);
        } else {
          setUniversityErrorMessage(
            "Unknown error while loading universities.",
          );
        }
      })
      .finally(() => {
        setIsLoadingUniversities(false);
      });
  }, []);

  useEffect(() => {
    if (selectedUniversityId === null) {
      return;
    }

    getFacultiesByUniversity(selectedUniversityId)
      .then((loadedFaculties) => {
        setFaculties(loadedFaculties);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setFacultyErrorMessage(error.message);
        } else {
          setFacultyErrorMessage("Unknown error while loading faculties.");
        }
      })
      .finally(() => {
        setIsLoadingFaculties(false);
      });
  }, [selectedUniversityId]);

  useEffect(() => {
    if (selectedFacultyId === null) {
      return;
    }

    getProgramsByFaculty(selectedFacultyId)
      .then((loadedPrograms) => {
        setPrograms(loadedPrograms);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setProgramErrorMessage(error.message);
        } else {
          setProgramErrorMessage("Unknown error while loading programs.");
        }
      })
      .finally(() => {
        setIsLoadingPrograms(false);
      });
  }, [selectedFacultyId]);

  useEffect(() => {
    if (selectedProgramId === null) {
      return;
    }

    getCurriculaByProgram(selectedProgramId)
      .then((loadedCurricula) => {
        setCurricula(loadedCurricula);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setCurriculumErrorMessage(error.message);
        } else {
          setCurriculumErrorMessage("Unknown error while loading curricula.");
        }
      })
      .finally(() => {
        setIsLoadingCurricula(false);
      });
  }, [selectedProgramId])

  function handleUniversityChange(
    event: React.ChangeEvent<HTMLSelectElement>,
  ): void {
    const value = event.target.value;

    setSelectedFacultyId(null);
    setFaculties([]);
    setFacultyErrorMessage(null);

    if (value === "") {
      setSelectedUniversityId(null);
      setIsLoadingFaculties(false);
      return;
    }

    const nextUniversityId = Number(value);

    setIsLoadingFaculties(true);
    setSelectedUniversityId(nextUniversityId);
  }

  function handleFacultyChange(event: React.ChangeEvent<HTMLSelectElement>): void {
    const value = event.target.value;

    setSelectedProgramId(null);
    setPrograms([]);
    setProgramErrorMessage(null);

    if (value === "") {
      setSelectedFacultyId(null);
      setIsLoadingPrograms(false);
      return;
    }

    setIsLoadingPrograms(true);
    setSelectedFacultyId(Number(value));
  }

  function handleProgramChange(event: React.ChangeEvent<HTMLSelectElement>): void {
    const value = event.target.value;

    setSelectedCurriculumId(null);
    setCurricula([]);
    setCurriculumErrorMessage(null);

    if (value === "") {
      setSelectedProgramId(null);
      setIsLoadingCurricula(false);
      return;
    }

    setIsLoadingCurricula(true);
    setSelectedProgramId(Number(value));
  }

  function handleCurriculumChange(event: React.ChangeEvent<HTMLSelectElement>): void {
    const value = event.target.value;

    if (value === "") {
      setSelectedCurriculumId(null);
      return;
    }

    setSelectedCurriculumId(Number(value));
  }

    return (
    <main className="academic-page">
      <section className="academic-page__header">
        <h1>Academic Catalog</h1>
        <p>
          Select your academic context to start building your exam calendar.
        </p>
      </section>

      <section className="academic-page__panel">
        {isLoadingUniversities && (
          <p className="academic-page__status">Loading universities...</p>
        )}

        {universityErrorMessage !== null && (
          <p className="academic-page__error">{universityErrorMessage}</p>
        )}

        {!isLoadingUniversities && universityErrorMessage === null && (
          <div className="academic-page__field">
            <label
              className="academic-page__label"
              htmlFor="university-select"
            >
              University
            </label>

            <select
              id="university-select"
              className="academic-page__select"
              value={selectedUniversityId ?? ""}
              onChange={handleUniversityChange}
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
                onChange={handleFacultyChange}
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
                onChange={handleProgramChange}
              >
                <option value="">Choose a program</option>

                {programs.map((program) => (
                  <option key={program.id} value={program.id}>
                    {program.level} - {program.name} - {program.language}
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
              <p className="academic-page__status">Loading programs...</p>
            )}

            {curriculumErrorMessage !== null && (
              <p className="academic-page__error">{curriculumErrorMessage}</p>
            )}

            {!isLoadingCurricula && curriculumErrorMessage === null && (
              <select
                id="curriculum-select"
                className="academic-page__select"
                value={selectedCurriculumId ?? ""}
                onChange={handleCurriculumChange}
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

        {selectedUniversityId !== null && (
          <p className="academic-page__selection-preview">
            Selected university ID: {selectedUniversityId}
          </p>
        )}

        {selectedFacultyId !== null && (
          <p className="academic-page__selection-preview">
            Selected faculty ID: {selectedFacultyId}
          </p>
        )}

        {selectedProgramId !== null && (
          <p className="academic-page__selection-preview">
            Selected program ID: {selectedProgramId}
          </p>
        )}

        {selectedCurriculumId !== null && (
          <p className="academic-page__selection-preview">
            Selected curriculum ID: {selectedCurriculumId}
          </p>
        )}
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
