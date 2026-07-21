import { useState, useEffect } from "react";

import { getAssessmentEventsBySubjectIds } from "../api/assessmentEventApi";
import type { AssessmentEventType } from "../types/academicEnums";
import type { AssessmentEventResponse } from "../types/assessmentEvent";

const defaultSelectedEventTypes: AssessmentEventType[] = [
  "MIDTERM",
  "MIDTERM_RETAKE",
];

interface AssessmentEventRequestState {
  requestedSubjectIds: number[] | null;
  assessmentEvents: AssessmentEventResponse[];
  errorMessage: string | null;
}

function useAssessmentEvents(selectedSubjectIds: number[]) {
  const [selectedEventTypes, setSelectedEventTypes] = useState<
    AssessmentEventType[]
  >([...defaultSelectedEventTypes]);

  const [requestState, setRequestState] = useState<AssessmentEventRequestState>(
    {
      requestedSubjectIds: null,
      assessmentEvents: [],
      errorMessage: null,
    },
  );

  const requestMatchesCurrentSelection =
    requestState.requestedSubjectIds === selectedSubjectIds;

  const hasSelectedSubjects = selectedSubjectIds.length > 0;

  const assessmentEvents = requestMatchesCurrentSelection
    ? requestState.assessmentEvents
    : [];

  const assessmentEventErrorMessage = requestMatchesCurrentSelection
    ? requestState.errorMessage
    : null;

  const isLoadingAssessmentEvents =
    hasSelectedSubjects && !requestMatchesCurrentSelection;

  const visibleAssessmentEvents = assessmentEvents.filter((assessmentEvent) =>
    selectedEventTypes.includes(assessmentEvent.eventType),
  );

  useEffect(() => {
    if (selectedSubjectIds.length === 0) {
      return;
    }

    let shouldUseResponse = true;

    getAssessmentEventsBySubjectIds(selectedSubjectIds)
      .then((loadedAssessmentEvents) => {
        if (shouldUseResponse) {
          setRequestState({
            requestedSubjectIds: selectedSubjectIds,
            assessmentEvents: loadedAssessmentEvents,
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
            : "Unknown error while loading assessment events.";

        setRequestState({
          requestedSubjectIds: selectedSubjectIds,
          assessmentEvents: [],
          errorMessage,
        });
      });

    return () => {
      shouldUseResponse = false;
    };
  }, [selectedSubjectIds]);

  function toggleEventType(eventType: AssessmentEventType): void {
    setSelectedEventTypes((previousEventTypes) => {
      if (previousEventTypes.includes(eventType)) {
        return previousEventTypes.filter((type) => type !== eventType);
      }

      return [...previousEventTypes, eventType];
    });
  }

  function resetAssessmentEventSelection(): void {
    setRequestState({
      requestedSubjectIds: null,
      assessmentEvents: [],
      errorMessage: null,
    });
    setSelectedEventTypes([...defaultSelectedEventTypes]);
  }

  return {
    selectedEventTypes,
    visibleAssessmentEvents,
    isLoadingAssessmentEvents,
    assessmentEventErrorMessage,
    toggleEventType,
    resetAssessmentEventSelection,
  };
}

export default useAssessmentEvents;
