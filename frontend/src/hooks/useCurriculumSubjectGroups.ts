import { useState, useEffect } from "react";
import type { CurriculumSubjectGroupResponse } from "../types/academicCatalog";
import { getCurriculumSubjectGroups } from "../api/academicCatalogApi";

interface CurriculumSubjectGroupRequestState {
  requestedCurriculumId: number | null;
  subjectGroups: CurriculumSubjectGroupResponse[];
  errorMessage: string | null;
}

function useCurriculumSubjectGroups(selectedCurriculumId: number | null) {
  const [requestState, setRequestState] =
    useState<CurriculumSubjectGroupRequestState>({
      requestedCurriculumId: null,
      subjectGroups: [],
      errorMessage: null,
    });

  const hasSelectedCurriculum = selectedCurriculumId !== null;

  const requestMatchesCurrentCurriculum =
    requestState.requestedCurriculumId === selectedCurriculumId;

  const subjectGroups =
    hasSelectedCurriculum && requestMatchesCurrentCurriculum
      ? requestState.subjectGroups
      : [];

  const subjectGroupErrorMessage =
    hasSelectedCurriculum && requestMatchesCurrentCurriculum
      ? requestState.errorMessage
      : null;

  const isLoadingSubjectGroups =
    hasSelectedCurriculum && !requestMatchesCurrentCurriculum;

  useEffect(() => {
    if (selectedCurriculumId === null) {
      return;
    }

    let shouldUseResponse = true;

    getCurriculumSubjectGroups(selectedCurriculumId)
      .then((loadedSubjectGroups) => {
        if (shouldUseResponse) {
          setRequestState({
            requestedCurriculumId: selectedCurriculumId,
            subjectGroups: loadedSubjectGroups,
            errorMessage: null,
          });
        }
      })
      .catch((error: unknown) => {
        if (!shouldUseResponse) {
          return;
        }

        const errorMessage =
          error instanceof Error
            ? error.message
            : "Unknown error while loading subject groups.";

        setRequestState({
          requestedCurriculumId: selectedCurriculumId,
          subjectGroups: [],
          errorMessage,
        });
      });
    return () => {
      shouldUseResponse = false;
    };
  }, [selectedCurriculumId]);

  return {
    subjectGroups,
    isLoadingSubjectGroups,
    subjectGroupErrorMessage,
  };
}

export default useCurriculumSubjectGroups;
