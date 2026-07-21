import { useEffect, useState } from "react";
import useAcademicCatalogSelection from "../../hooks/useAcademicCatalogSelection";

import { getCurriculumSubjectGroups } from "../../api/academicCatalogApi";
import { getAssessmentEventsBySubjectIds } from "../../api/assessmentEventApi";
import { type CurriculumSubjectGroupResponse } from "../../types/academicCatalog";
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
  const {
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
  } = useAcademicCatalogSelection();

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
    resetSubjectSelection();
    selectUniversity(nextUniversityId);
  }

  function handleFacultyChange(nextFacultyId: number | null): void {
    resetSubjectSelection();
    selectFaculty(nextFacultyId);
  }

  function handleProgramChange(nextProgramId: number | null): void {
    resetSubjectSelection();
    selectProgram(nextProgramId);
  }

  function handleCurriculumChange(nextCurriculumId: number | null): void {
    resetSubjectSelection();

    if (nextCurriculumId !== null) {
      setIsLoadingSubjectGroups(true);
    }

    selectCurriculum(nextCurriculumId);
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
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
