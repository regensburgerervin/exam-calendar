import { useState } from "react";

import type {
  CurriculumSubjectGroupResponse,
} from "../types/academicCatalog";

function useSubjectSelection(
  subjectGroups: CurriculumSubjectGroupResponse[],
  onSelectedSubjectIdsChange: (subjectIds: number[]) => void,
) {
  const [activeRequirementGroupId, setActiveRequirementGroupId] = useState<
    number | null
  >(null);

  const [selectedSemesterNumber, setSelectedSemesterNumber] = useState<
    number | null
  >(null);

  const [selectedSubjectIds, setSelectedSubjectIds] = useState<number[]>([]);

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

  function applySelectedSubjectIds(nextSubjectIds: number[]): void {
    setSelectedSubjectIds(nextSubjectIds);
    onSelectedSubjectIdsChange(nextSubjectIds);
  }

  function selectRequirementGroup(requirementGroupId: number | null): void {
    setActiveRequirementGroupId(requirementGroupId);
  }

  function selectSemester(semesterNumber: number | null): void {
    setSelectedSemesterNumber(semesterNumber);
  }

  function toggleSubject(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.includes(subjectId)
      ? selectedSubjectIds.filter((id) => id !== subjectId)
      : [...selectedSubjectIds, subjectId];

    applySelectedSubjectIds(nextSubjectIds);
  }

  function removeSubject(subjectId: number): void {
    const nextSubjectIds = selectedSubjectIds.filter((id) => id !== subjectId);

    applySelectedSubjectIds(nextSubjectIds);
  }

  function resetSubjectSelection(): void {
    setActiveRequirementGroupId(null);
    setSelectedSemesterNumber(null);
    applySelectedSubjectIds([]);
  }

  return {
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
  };
}

export default useSubjectSelection;
