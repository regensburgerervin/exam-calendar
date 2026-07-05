import { useEffect, useState } from "react";

import {
  getCurriculaByProgram,
  getCurriculumSubjectGroups,
  getFacultiesByUniversity,
  getProgramsByFaculty,
  getUniversities,
} from "../../api/academicCatalogApi";
import { getAssessmentEventsBySubjectIds } from "../../api/assessmentEventApi";
import {
  type CurriculumResponse,
  type CurriculumSubjectGroupResponse,
  type FacultyResponse,
  type ProgramResponse,
  type UniversityResponse,
} from "../../types/academicCatalog";
import type { AssessmentEventType } from "../../types/academicEnums";
import type { AssessmentEventResponse } from "../../types/assessmentEvent";

import AssessmentEventSection from "./AssessmentEventSection";
import SubjectSelectionSection from "./SubjectSelectionSection";

import "./AcademicCatalogPage.css";
import AcademicSelectionPanel from "./AcademicSelectionPanel";

const defaultSelectedEventTypes: AssessmentEventType[] = [
  "MIDTERM",
  "MIDTERM_RETAKE",
];

function AcademicCatalogPage() {
  const [universities, setUniversities] = useState<UniversityResponse[]>([]);
  const [selectedUniversityId, setSelectedUniversityId] = useState<
    number | null
  >(null);
  const [isLoadingUniversities, setIsLoadingUniversities] =
    useState<boolean>(true);
  const [universityErrorMessage, setUniversityErrorMessage] = useState<
    string | null
  >(null);

  const [faculties, setFaculties] = useState<FacultyResponse[]>([]);
  const [selectedFacultyId, setSelectedFacultyId] = useState<number | null>(
    null,
  );
  const [isLoadingFaculties, setIsLoadingFaculties] = useState<boolean>(false);
  const [facultyErrorMessage, setFacultyErrorMessage] = useState<string | null>(
    null,
  );

  const [programs, setPrograms] = useState<ProgramResponse[]>([]);
  const [selectedProgramId, setSelectedProgramId] = useState<number | null>(
    null,
  );
  const [isLoadingPrograms, setIsLoadingPrograms] = useState<boolean>(false);
  const [programErrorMessage, setProgramErrorMessage] = useState<string | null>(
    null,
  );

  const [curricula, setCurricula] = useState<CurriculumResponse[]>([]);
  const [selectedCurriculumId, setSelectedCurriculumId] = useState<
    number | null
  >(null);
  const [isLoadingCurricula, setIsLoadingCurricula] = useState<boolean>(false);
  const [curriculumErrorMessage, setCurriculumErrorMessage] = useState<
    string | null
  >(null);

  const [subjectGroups, setSubjectGroups] = useState<
    CurriculumSubjectGroupResponse[]
  >([]);
  const [isLoadingSubjectGroups, setIsLoadingSubjectGroups] =
    useState<boolean>(false);
  const [subjectGroupErrorMessage, setSubjectGroupErrorMessage] = useState<
    string | null
  >(null);

  const [activeRequirementGroupId, setActiveRequirementGroupId] = useState<
    number | null
  >(null);
  const [selectedSemesterNumber, setSelectedSemesterNumber] = useState<
    number | null
  >(null);

  const [selectedSubjectIds, setSelectedSubjectIds] = useState<number[]>([]);

  const [assessmentEvents, setAssessmentEvents] = useState<
    AssessmentEventResponse[]
  >([]);
  const [isLoadingAssessmentEvents, setIsLoadingAssessmentEvents] =
    useState<boolean>(false);
  const [assessmentEventErrorMessage, setAssessmentEventErrorMessage] =
    useState<string | null>(null);
  const [selectedEventTypes, setSelectedEventTypes] = useState<
    AssessmentEventType[]
  >(defaultSelectedEventTypes);

  const selectedCurriculum = curricula.find(
    (curriculum) => curriculum.id === selectedCurriculumId,
  );

  const semesterNumbers =
    selectedCurriculum === undefined
      ? []
      : Array.from(
          { length: selectedCurriculum.totalSemesters },
          (_, index) => index + 1,
        );

  const visibleSubjectGroups = subjectGroups.filter((group) => {
    if (activeRequirementGroupId === null) {
      return true;
    }

    return group.requirementGroupId === activeRequirementGroupId;
  });

  const subjectsFromVisibleGroups = visibleSubjectGroups.flatMap(
    (group) => group.subjects,
  );

  const semesterFilteredSubjects = subjectsFromVisibleGroups.filter(
    (subject) => {
      if (selectedSemesterNumber === null) {
        return true;
      }

      return subject.recommendedSemester === selectedSemesterNumber;
    },
  );

  const availableSubjects = semesterFilteredSubjects.filter(
    (subject) => !selectedSubjectIds.includes(subject.subjectId),
  );

  const allSubjects = subjectGroups.flatMap((group) => group.subjects);
  const selectedSubjects = allSubjects.filter((subject) =>
    selectedSubjectIds.includes(subject.subjectId),
  );

  const visibleAssessmentEvents = assessmentEvents.filter((assessmentEvent) =>
    selectedEventTypes.includes(assessmentEvent.eventType),
  );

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
  }, [selectedProgramId]);

  useEffect(() => {
    if (selectedCurriculumId === null) {
      return;
    }

    getCurriculumSubjectGroups(selectedCurriculumId)
      .then((loadedSubjectGroups) => {
        setSubjectGroups(loadedSubjectGroups);
      })
      .catch((error: unknown) => {
        if (error instanceof Error) {
          setSubjectGroupErrorMessage(error.message);
        } else {
          setSubjectGroupErrorMessage(
            "Unknown error while loading subject groups.",
          );
        }
      })
      .finally(() => {
        setIsLoadingSubjectGroups(false);
      });
  }, [selectedCurriculumId]);

  useEffect(() => {
    if (selectedSubjectIds.length === 0) {
      return;
    }

    let shouldUseResponse = true;

    getAssessmentEventsBySubjectIds(selectedSubjectIds)
      .then((loadedAssessmentEvents) => {
        if (shouldUseResponse) {
          setAssessmentEvents(loadedAssessmentEvents);
        }
      })
      .catch((error: unknown) => {
        if (!shouldUseResponse) {
          return;
        }

        if (error instanceof Error) {
          setAssessmentEventErrorMessage(error.message);
        } else {
          setAssessmentEventErrorMessage(
            "Unknown error while loading assessment events.",
          );
        }
      })
      .finally(() => {
        if (shouldUseResponse) {
          setIsLoadingAssessmentEvents(false);
        }
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedSubjectIds]);

  function handleUniversityChange(nextUniversityId: number | null): void {
    resetFacultySelection();

    if (nextUniversityId === null) {
      setSelectedUniversityId(null);
      return;
    }

    setIsLoadingFaculties(true);
    setSelectedUniversityId(nextUniversityId);
  }

  function handleFacultyChange(nextFacultyId: number | null): void {
    resetProgramSelection();

    if (nextFacultyId === null) {
      setSelectedFacultyId(null);
      return;
    }

    setIsLoadingPrograms(true);
    setSelectedFacultyId(nextFacultyId);
  }

  function handleProgramChange(nextProgramId: number | null): void {
    resetCurriculumSelection();

    if (nextProgramId === null) {
      setSelectedProgramId(null);
      return;
    }

    setIsLoadingCurricula(true);
    setSelectedProgramId(nextProgramId);
  }

  function handleCurriculumChange(nextCurriculumId: number | null): void {
    resetSubjectSelection();

    if (nextCurriculumId === null) {
      setSelectedCurriculumId(null);
      return;
    }

    setIsLoadingSubjectGroups(true);
    setSelectedCurriculumId(nextCurriculumId);
  }

  function handleRequirementGroupChange(
    requirementGroupId: number | null,
  ): void {
    setActiveRequirementGroupId(requirementGroupId);
  }

  function handleSemesterChange(semesterNumber: number | null): void {
    setSelectedSemesterNumber(semesterNumber);
  }

  function handleSubjectToggle(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.includes(subjectId)
      ? selectedSubjectIds.filter((id) => id !== subjectId)
      : [...selectedSubjectIds, subjectId];

    applySelectedSubjectIds(nextSubjectIds);
  }

  function handleSubjectRemove(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.filter((id) => id !== subjectId);

    applySelectedSubjectIds(nextSubjectIds);
  }

  function handleEventTypeToggle(eventType: AssessmentEventType): void {
    setSelectedEventTypes((previousEventTypes) => {
      if (previousEventTypes.includes(eventType)) {
        return previousEventTypes.filter((type) => type !== eventType);
      }

      return [...previousEventTypes, eventType];
    });
  }

  function applySelectedSubjectIds(nextSubjectIds: number[]): void {
    setSelectedSubjectIds(nextSubjectIds);
    setAssessmentEventErrorMessage(null);

    if (nextSubjectIds.length === 0) {
      setAssessmentEvents([]);
      setIsLoadingAssessmentEvents(false);
      return;
    }

    setAssessmentEvents([]);
    setIsLoadingAssessmentEvents(true);
  }

  function resetFacultySelection(): void {
    setSelectedFacultyId(null);
    setFaculties([]);
    setFacultyErrorMessage(null);
    setIsLoadingFaculties(false);

    resetProgramSelection();
  }

  function resetProgramSelection(): void {
    setSelectedProgramId(null);
    setPrograms([]);
    setProgramErrorMessage(null);
    setIsLoadingPrograms(false);

    resetCurriculumSelection();
  }

  function resetCurriculumSelection(): void {
    setSelectedCurriculumId(null);
    setCurricula([]);
    setCurriculumErrorMessage(null);
    setIsLoadingCurricula(false);

    resetSubjectSelection();
  }

  function resetSubjectSelection(): void {
    setSubjectGroups([]);
    setSubjectGroupErrorMessage(null);
    setIsLoadingSubjectGroups(false);
    setActiveRequirementGroupId(null);
    setSelectedSemesterNumber(null);
    setSelectedSubjectIds([]);

    resetAssessmentEventSelection();
  }

  function resetAssessmentEventSelection(): void {
    setAssessmentEvents([]);
    setAssessmentEventErrorMessage(null);
    setIsLoadingAssessmentEvents(false);
    setSelectedEventTypes([...defaultSelectedEventTypes]);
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
        <AcademicSelectionPanel
          universities={universities}
          faculties={faculties}
          programs={programs}
          curricula={curricula}
          selectedUniversityId={selectedUniversityId}
          selectedFacultyId={selectedFacultyId}
          selectedProgramId={selectedProgramId}
          selectedCurriculumId={selectedCurriculumId}
          isLoadingUniversities={isLoadingUniversities}
          isLoadingFaculties={isLoadingFaculties}
          isLoadingPrograms={isLoadingPrograms}
          isLoadingCurricula={isLoadingCurricula}
          universityErrorMessage={universityErrorMessage}
          facultyErrorMessage={facultyErrorMessage}
          programErrorMessage={programErrorMessage}
          curriculumErrorMessage={curriculumErrorMessage}
          onUniversityChange={handleUniversityChange}
          onFacultyChange={handleFacultyChange}
          onProgramChange={handleProgramChange}
          onCurriculumChange={handleCurriculumChange}
        />

        {selectedCurriculumId !== null && (
          <SubjectSelectionSection
            subjectGroups={subjectGroups}
            semesterNumbers={semesterNumbers}
            activeRequirementGroupId={activeRequirementGroupId}
            selectedSemesterNumber={selectedSemesterNumber}
            availableSubjects={availableSubjects}
            selectedSubjects={selectedSubjects}
            isLoadingSubjectGroups={isLoadingSubjectGroups}
            subjectGroupErrorMessage={subjectGroupErrorMessage}
            onRequirementGroupChange={handleRequirementGroupChange}
            onSemesterChange={handleSemesterChange}
            onSubjectToggle={handleSubjectToggle}
            onSubjectRemove={handleSubjectRemove}
          >
            <AssessmentEventSection
              selectedSubjectCount={selectedSubjectIds.length}
              selectedEventTypes={selectedEventTypes}
              visibleAssessmentEvents={visibleAssessmentEvents}
              isLoadingAssessmentEvents={isLoadingAssessmentEvents}
              assessmentEventErrorMessage={assessmentEventErrorMessage}
              onEventTypeToggle={handleEventTypeToggle}
            />
          </SubjectSelectionSection>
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
