import { useEffect, useState } from "react";

import {
  getCurriculaByProgram,
  getFacultiesByUniversity,
  getProgramsByFaculty,
  getUniversities,
} from "../api/academicCatalogApi";

import type {
  CurriculumResponse,
  FacultyResponse,
  ProgramResponse,
  UniversityResponse,
} from "../types/academicCatalog";

function getErrorMessage(error: unknown, fallbackMessage: string): string {
  return error instanceof Error ? error.message : fallbackMessage;
}

function useAcademicCatalogSelection() {
  const [universities, setUniversities] = useState<UniversityResponse[]>([]);
  const [selectedUniversityId, setSelectedUniversityId] = useState<
    number | null
  >(null);
  const [isLoadingUniversities, setIsLoadingUniversities] = useState(true);
  const [universityErrorMessage, setUniversityErrorMessage] = useState<
    string | null
  >(null);

  const [faculties, setFaculties] = useState<FacultyResponse[]>([]);
  const [selectedFacultyId, setSelectedFacultyId] = useState<number | null>(
    null,
  );
  const [isLoadingFaculties, setIsLoadingFaculties] = useState(false);
  const [facultyErrorMessage, setFacultyErrorMessage] = useState<string | null>(
    null,
  );

  const [programs, setPrograms] = useState<ProgramResponse[]>([]);
  const [selectedProgramId, setSelectedProgramId] = useState<number | null>(
    null,
  );
  const [isLoadingPrograms, setIsLoadingPrograms] = useState(false);
  const [programErrorMessage, setProgramErrorMessage] = useState<string | null>(
    null,
  );

  const [curricula, setCurricula] = useState<CurriculumResponse[]>([]);
  const [selectedCurriculumId, setSelectedCurriculumId] = useState<
    number | null
  >(null);
  const [isLoadingCurricula, setIsLoadingCurricula] = useState(false);
  const [curriculumErrorMessage, setCurriculumErrorMessage] = useState<
    string | null
  >(null);

  useEffect(() => {
    let shouldUseResponse = true;

    getUniversities()
      .then((loadedUniversities) => {
        if (shouldUseResponse) {
          setUniversities(loadedUniversities);
        }
      })
      .catch((error: unknown) => {
        if (shouldUseResponse) {
          setUniversityErrorMessage(
            getErrorMessage(error, "Unknown error while loading universities."),
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingUniversities(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, []);

  useEffect(() => {
    if (selectedUniversityId === null) {
      return;
    }

    let shouldUseResponse = true;

    getFacultiesByUniversity(selectedUniversityId)
      .then((loadedFaculties) => {
        if (shouldUseResponse) {
          setFaculties(loadedFaculties);
        }
      })
      .catch((error: unknown) => {
        if (shouldUseResponse) {
          setFacultyErrorMessage(
            getErrorMessage(error, "Unknown error while loading faculties."),
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingFaculties(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedUniversityId]);

  useEffect(() => {
    if (selectedFacultyId === null) {
      return;
    }

    let shouldUseResponse = true;

    getProgramsByFaculty(selectedFacultyId)
      .then((loadedPrograms) => {
        if (shouldUseResponse) {
          setPrograms(loadedPrograms);
        }
      })
      .catch((error: unknown) => {
        if (shouldUseResponse) {
          setProgramErrorMessage(
            getErrorMessage(error, "Unknown error while loading programs."),
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingPrograms(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedFacultyId]);

  useEffect(() => {
    if (selectedProgramId === null) {
      return;
    }

    let shouldUseResponse = true;

    getCurriculaByProgram(selectedProgramId)
      .then((loadedCurricula) => {
        if (shouldUseResponse) {
          setCurricula(loadedCurricula);
        }
      })
      .catch((error: unknown) => {
        if (shouldUseResponse) {
          setCurriculumErrorMessage(
            getErrorMessage(error, "Unknown error while loading curricula."),
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingCurricula(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedProgramId]);

  function resetCurriculumSelection(): void {
    setSelectedCurriculumId(null);
    setCurricula([]);
    setCurriculumErrorMessage(null);
    setIsLoadingCurricula(false);
  }

  function resetProgramSelection(): void {
    setSelectedProgramId(null);
    setPrograms([]);
    setProgramErrorMessage(null);
    setIsLoadingPrograms(false);

    resetCurriculumSelection();
  }

  function resetFacultySelection(): void {
    setSelectedFacultyId(null);
    setFaculties([]);
    setFacultyErrorMessage(null);
    setIsLoadingFaculties(false);

    resetProgramSelection();
  }

  function selectUniversity(universityId: number | null): void {
    resetFacultySelection();
    setSelectedUniversityId(universityId);

    if (universityId !== null) {
      setIsLoadingFaculties(true);
    }
  }

  function selectFaculty(facultyId: number | null): void {
    resetProgramSelection();
    setSelectedFacultyId(facultyId);

    if (facultyId !== null) {
      setIsLoadingPrograms(true);
    }
  }

  function selectProgram(programId: number | null): void {
    resetCurriculumSelection();
    setSelectedProgramId(programId);

    if (programId !== null) {
      setIsLoadingCurricula(true);
    }
  }

  function selectCurriculum(curriculumId: number | null): void {
    setSelectedCurriculumId(curriculumId);
  }

  return {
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
    selectUniversity,
    selectFaculty,
    selectProgram,
    selectCurriculum,
  };
}

export default useAcademicCatalogSelection;
