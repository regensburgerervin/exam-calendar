import type { AssessmentEventType } from "../../types/academicEnums";
import type { AssessmentEventResponse } from "../../types/assessmentEvent"
import { formatAssessmentEventType, formatDateTime } from "../../utils/academicFormatters";
import CalendarExportButton from "../CalendarExportButton";

const assessmentEventTypeOptions: AssessmentEventType[] = [
  "FINAL_EXAM",
  "MIDTERM",
  "MIDTERM_RETAKE",
  "MIDTERM_SECOND_RETAKE",
  "ASSIGNMENT_DEADLINE",
  "OTHER",
];
interface AssessmentEventSectionProps {
  selectedSubjectCount: number;
  selectedEventTypes: AssessmentEventType[];
  visibleAssessmentEvents: AssessmentEventResponse[];
  isLoadingAssessmentEvents: boolean;
  assessmentEventErrorMessage: string | null;
  onEventTypeToggle: (eventType: AssessmentEventType) => void;
}

function AssessmentEventSection({
  selectedSubjectCount,
  selectedEventTypes,
  visibleAssessmentEvents,
  isLoadingAssessmentEvents,
  assessmentEventErrorMessage,
  onEventTypeToggle,
}: AssessmentEventSectionProps) {
  if (selectedSubjectCount === 0) {
    return null;
  }

  const visibleAssessmentEventIds = visibleAssessmentEvents.map(
    (assessmentEvent) => assessmentEvent.id
  )

  return (
    <section className="academic-page__events">
      <div className="academic-page__events-header">
        <h2>Assessment events</h2>
        <p>
          Choose which event types should be included for your selected
          subjects.
        </p>
      </div>

      <div className="academic-page__event-options">
        {assessmentEventTypeOptions.map((option) => (
          <label key={option} className="academic-page__event-option">
            <input
              type="checkbox"
              checked={selectedEventTypes.includes(option)}
              onChange={() => onEventTypeToggle(option)}
            />

            <span>{formatAssessmentEventType(option)}</span>
          </label>
        ))}
      </div>

      {isLoadingAssessmentEvents && (
        <p className="academic-page__status">Loading assessment events...</p>
      )}

      {assessmentEventErrorMessage !== null && (
        <p className="academic-page__error">{assessmentEventErrorMessage}</p>
      )}

      {!isLoadingAssessmentEvents &&
        assessmentEventErrorMessage === null &&
        visibleAssessmentEvents.length === 0 && (
          <p className="academic-page__status">
            No assessment events match the selected event types.
          </p>
        )}

      <CalendarExportButton assessmentEventIds={visibleAssessmentEventIds} />

      {!isLoadingAssessmentEvents &&
        assessmentEventErrorMessage === null &&
        visibleAssessmentEvents.length > 0 && (
          <div className="academic-page__event-list">
            {visibleAssessmentEvents.map((assessmentEvent) => (
              <article
                key={assessmentEvent.id}
                className="academic-page__event-card"
              >
                <div>
                  <h3 className="academic-page__event-title">
                    {assessmentEvent.subjectCode} - {formatAssessmentEventType(assessmentEvent.eventType)}
                  </h3>

                  <p className="academic-page__event-subject">
                    {assessmentEvent.subjectName}
                  </p>
                </div>

                <div className="academic-page__event-meta">
                  <span>Starts: {formatDateTime(assessmentEvent.startsAt)}</span>

                  {assessmentEvent.endsAt !== null && (
                    <span>Ends: {formatDateTime(assessmentEvent.endsAt)}</span>
                  )}

                  {assessmentEvent.location !== null && (
                    <span>Location: {assessmentEvent.location}</span>
                  )}

                  {assessmentEvent.optional && <span>Optional event</span>}

                  {assessmentEvent.defaultIncluded && (
                    <span>Included by default</span>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
    </section>
  );
}

export default AssessmentEventSection;
