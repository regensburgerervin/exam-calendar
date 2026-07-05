import type { AssessmentEventType } from "./academicEnums";

export interface AssessmentEventResponse {
    id: number;
    subjectId: number;
    subjectCode: string;
    subjectName: string;
    eventType: AssessmentEventType;
    startsAt: string;
    endsAt: string | null;
    location: string | null;
    sourceUrl: string | null;
    optional: boolean;
    defaultIncluded: boolean;
}

