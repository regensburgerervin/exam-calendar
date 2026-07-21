import { useEffect, useState } from "react";
import useAcademicCatalogSelection from "../../hooks/useAcademicCatalogSelection";
import useSubjectSelection from "../../hooks/useSubjectSelection";
import useAssessmentEvents from "../../hooks/useAssessmentEvents";

import { getCurriculumSubjectGroups } from "../../api/academicCatalogApi";
import { type CurriculumSubjectGroupResponse } from "../../types/academicCatalog";

import AssessmentEventSection from "./AssessmentEventSection";
import SubjectSelectionSection from "./SubjectSelectionSection";

import "./AcademicCatalogPage.css";
import AcademicSelectionPanel from "./AcademicSelectionPanel";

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

  const {
    activeRequirementGroupId,
    selectedSemesterNumber,
    selectedSubjectIds,
    availableSubjects,
    selectedSubjects,
    selectRequirementGroup,
    selectSemester,
    toggleSubject,
    removeSubject,
    resetSubjectSelection,
  } = useSubjectSelection(subjectGroups);

  const {
    selectedEventTypes,
    visibleAssessmentEvents,
    isLoadingAssessmentEvents,
    assessmentEventErrorMessage,
    toggleEventType,
    resetAssessmentEventSelection,
  } = useAssessmentEvents(selectedSubjectIds);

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

  function handleUniversityChange(nextUniversityId: number | null): void {
    resetSubjectWorkflow();
    selectUniversity(nextUniversityId);
  }

  function handleFacultyChange(nextFacultyId: number | null): void {
    resetSubjectWorkflow();
    selectFaculty(nextFacultyId);
  }

  function handleProgramChange(nextProgramId: number | null): void {
    resetSubjectWorkflow();
    selectProgram(nextProgramId);
  }

  function handleCurriculumChange(nextCurriculumId: number | null): void {
    resetSubjectWorkflow();

    if (nextCurriculumId !== null) {
      setIsLoadingSubjectGroups(true);
    }

    selectCurriculum(nextCurriculumId);
  }

  function resetSubjectWorkflow(): void {
    setSubjectGroups([]);
    setSubjectGroupErrorMessage(null);
    setIsLoadingSubjectGroups(false);

    resetSubjectSelection();
    resetAssessmentEventSelection();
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
            onRequirementGroupChange={selectRequirementGroup}
            onSemesterChange={selectSemester}
            onSubjectToggle={toggleSubject}
            onSubjectRemove={removeSubject}
          >
            <AssessmentEventSection
              selectedSubjectCount={selectedSubjectIds.length}
              selectedEventTypes={selectedEventTypes}
              visibleAssessmentEvents={visibleAssessmentEvents}
              isLoadingAssessmentEvents={isLoadingAssessmentEvents}
              assessmentEventErrorMessage={assessmentEventErrorMessage}
              onEventTypeToggle={toggleEventType}
            />
          </SubjectSelectionSection>
        )}
      </section>
    </main>
  );
}

export default AcademicCatalogPage;
