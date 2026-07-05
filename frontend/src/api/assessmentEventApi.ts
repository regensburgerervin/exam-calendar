import type { AssessmentEventResponse } from "../types/assessmentEvent";
import { fetchJson } from "./apiClient";

export async function getAssessmentEventsBySubjectIds(
    subjectIds: number[]
): Promise<AssessmentEventResponse[]> {
    if (subjectIds.length === 0) {
        return [];
    }

    const params = new URLSearchParams();

    subjectIds.forEach((subjectIds) => {
        params.append("subjectIds", subjectIds.toString());
    });

    return fetchJson<AssessmentEventResponse[]>(
        `/api/assessment-events?${params.toString()}`,
        "assessment events"
    );
}